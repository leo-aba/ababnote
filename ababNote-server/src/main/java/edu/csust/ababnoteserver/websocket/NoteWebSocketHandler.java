package edu.csust.ababnoteserver.websocket;

import com.google.gson.Gson;
import edu.csust.ababnoteserver.entity.NoteSyncMessage;
import edu.csust.ababnoteserver.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoteWebSocketHandler extends TextWebSocketHandler {

    private static final String USER_ID_ATTR = "userId";

    private final SessionService sessionService;
    private final Gson gson = new Gson();
    private final Map<Integer, CopyOnWriteArrayList<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = extractToken(session.getUri());
        Integer userId = sessionService.getUserId(token);
        if (userId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("invalid token"));
            return;
        }

        session.getAttributes().put(USER_ID_ATTR, userId);
        userSessions.computeIfAbsent(userId, key -> new CopyOnWriteArrayList<>()).add(session);
        log.info("WebSocket connected, userId={}, sessionId={}", userId, session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        removeSession(session);
    }

    public void sendToUser(Integer userId, String note) {
        List<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        NoteSyncMessage message = NoteSyncMessage.builder()
                .type("note_updated")
                .userId(userId)
                .note(note == null ? "" : note)
                .build();

        try {
            String payload = gson.toJson(message);
            TextMessage textMessage = new TextMessage(payload);
            for (WebSocketSession session : sessions) {
                if (!session.isOpen()) {
                    removeSession(session);
                    continue;
                }
                session.sendMessage(textMessage);
            }
        } catch (IOException e) {
            log.error("WebSocket send failed, userId={}", userId, e);
        }
    }

    private void removeSession(WebSocketSession session) {
        Object userIdValue = session.getAttributes().get(USER_ID_ATTR);
        if (!(userIdValue instanceof Integer userId)) {
            return;
        }

        CopyOnWriteArrayList<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null) {
            return;
        }

        sessions.remove(session);
        if (sessions.isEmpty()) {
            userSessions.remove(userId);
        }
        log.info("WebSocket disconnected, userId={}, sessionId={}", userId, session.getId());
    }

    private String extractToken(URI uri) {
        if (uri == null) {
            return null;
        }

        return UriComponentsBuilder.fromUri(uri)
                .build()
                .getQueryParams()
                .getFirst("token");
    }
}
