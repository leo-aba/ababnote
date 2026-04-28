package com.stickynotes.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stickynotes.config.AppConfig;
import com.stickynotes.model.UserSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class AuthService {
    private final String loginEndpoint;
    private final String registerEndpoint;
    private final String changePasswordEndpoint;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final Gson gson = new Gson();

    public AuthService() {
        this(new AppConfig());
    }

    public AuthService(AppConfig appConfig) {
        this.loginEndpoint = appConfig.getLoginUrl();
        this.registerEndpoint = appConfig.getRegisterUrl();
        this.changePasswordEndpoint = appConfig.getChangePasswordUrl();
    }

    public UserSession login(String userName, String password) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("userName", userName);
        body.addProperty("userPassword", password);

        HttpRequest request = HttpRequest.newBuilder(URI.create(loginEndpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorMessage = parseErrorMessage(response.body());
            throw new IOException(errorMessage.isBlank() ? "登录失败，HTTP " + response.statusCode() : errorMessage);
        }

        return gson.fromJson(response.body(), UserSession.class);
    }

    public String register(String userName, String password) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("userName", userName);
        body.addProperty("userPassword", password);

        HttpRequest request = HttpRequest.newBuilder(URI.create(registerEndpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorMessage = parseErrorMessage(response.body());
            throw new IOException(errorMessage.isBlank() ? "注册失败，HTTP " + response.statusCode() : errorMessage);
        }

        return response.body();
    }

    public String changePassword(UserSession session, String oldPassword, String newPassword) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("oldPassword", oldPassword);
        body.addProperty("newPassword", newPassword);

        HttpRequest request = HttpRequest.newBuilder(URI.create(changePasswordEndpoint))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + session.getToken())
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorMessage = parseErrorMessage(response.body());
            throw new IOException(errorMessage.isBlank() ? "修改密码失败，HTTP " + response.statusCode() : errorMessage);
        }

        return response.body();
    }

    public boolean validateSession(UserSession session) {
        if (session == null || session.getToken() == null || session.getToken().isBlank()) {
            return false;
        }

        try {
            new RemoteNoteService(new AppConfig(), session).fetchContent();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String parseErrorMessage(String body) {
        try {
            JsonObject jsonObject = JsonParser.parseString(body).getAsJsonObject();
            if (jsonObject.has("message") && !jsonObject.get("message").isJsonNull()) {
                return jsonObject.get("message").getAsString();
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
