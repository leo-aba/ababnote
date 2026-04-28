package edu.csust.ababnoteserver.service;

import edu.csust.ababnoteserver.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    private final Map<String, Integer> sessions = new ConcurrentHashMap<>();

    public String createSession(User user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, user.getId());
        return token;
    }

    public int requireUserId(String token) {
        Integer userId = sessions.get(token);
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录已失效，请重新登录");
        }
        return userId;
    }

    public Integer getUserId(String token) {
        return sessions.get(token);
    }

    public void invalidateUserSessions(int userId) {
        Map<String, Integer> snapshot = new HashMap<>(sessions);
        for (Map.Entry<String, Integer> entry : snapshot.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == userId) {
                sessions.remove(entry.getKey());
            }
        }
    }
}
