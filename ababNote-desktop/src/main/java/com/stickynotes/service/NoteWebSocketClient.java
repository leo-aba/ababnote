package com.stickynotes.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stickynotes.config.AppConfig;
import com.stickynotes.model.UserSession;

import javax.swing.SwingUtilities;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class NoteWebSocketClient implements WebSocket.Listener {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ScheduledExecutorService reconnectScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "note-ws-reconnect");
        thread.setDaemon(true);
        return thread;
    });
    private final String wsUrl;
    private final Consumer<String> onRemoteContentChanged;
    private volatile boolean closed;
    private volatile WebSocket webSocket;

    public NoteWebSocketClient(AppConfig appConfig, UserSession session, Consumer<String> onRemoteContentChanged) {
        this.wsUrl = appConfig.getRemoteNoteWsUrl() + "?token=" + URLEncoder.encode(session.getToken(), StandardCharsets.UTF_8);
        this.onRemoteContentChanged = onRemoteContentChanged;
    }

    public void connect() {
        closed = false;
        openSocket();
    }

    public void close() {
        closed = true;
        WebSocket current = webSocket;
        webSocket = null;
        if (current != null) {
            current.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
        }
        reconnectScheduler.shutdownNow();
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        this.webSocket = webSocket;
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        try {
            JsonObject payload = JsonParser.parseString(data.toString()).getAsJsonObject();
            String type = payload.has("type") && !payload.get("type").isJsonNull()
                    ? payload.get("type").getAsString() : "";
            if ("note_updated".equals(type)) {
                String content = payload.has("note") && !payload.get("note").isJsonNull()
                        ? payload.get("note").getAsString() : "";
                SwingUtilities.invokeLater(() -> onRemoteContentChanged.accept(content));
            }
        } catch (Exception e) {
            System.err.println("处理 WebSocket 消息失败: " + e.getMessage());
        }
        webSocket.request(1);
        return null;
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        scheduleReconnect();
        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        scheduleReconnect();
    }

    private void openSocket() {
        httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create(wsUrl), this)
                .exceptionally(error -> {
                    scheduleReconnect();
                    return null;
                });
    }

    private void scheduleReconnect() {
        if (closed || reconnectScheduler.isShutdown()) {
            return;
        }
        reconnectScheduler.schedule(this::openSocket, 3, TimeUnit.SECONDS);
    }
}
