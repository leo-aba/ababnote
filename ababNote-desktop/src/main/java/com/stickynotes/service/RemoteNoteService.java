package com.stickynotes.service;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.stickynotes.config.AppConfig;
import com.stickynotes.model.UserSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 负责与 Spring Boot 后端的 /note 接口通信。
 * 这里只处理正文的读取与更新，不关心窗口位置、颜色等本地状态。
 */
public class RemoteNoteService {
    private final String noteEndpoint;
    private final String token;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final Gson gson = new Gson();

    /**
     * 使用默认应用配置创建远程服务。
     */
    public RemoteNoteService() {
        this(new AppConfig(), null);
    }

    /**
     * 使用指定配置创建远程服务。
     *
     * @param appConfig 应用配置，提供远程接口地址
     */
    public RemoteNoteService(AppConfig appConfig, UserSession userSession) {
        this.noteEndpoint = appConfig.getRemoteNoteUrl();
        this.token = userSession == null ? null : userSession.getToken();
    }

    /**
     * 从远程接口读取便签正文。
     *
     * @return 远程便签正文
     * @throws IOException 网络异常或返回非 2xx 状态码时抛出
     * @throws InterruptedException 当前线程被中断时抛出
     */
    public String fetchContent() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(noteEndpoint))
                .header("Authorization", buildAuthorizationHeader())
                .GET()
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("读取远程便签失败，HTTP " + response.statusCode());
        }
        return response.body();
    }

    /**
     * 将正文内容更新到远程接口。
     *
     * @param content 要保存的便签正文，允许为空
     * @throws IOException 网络异常或返回非 2xx 状态码时抛出
     * @throws InterruptedException 当前线程被中断时抛出
     */
    public void updateContent(String content) throws IOException, InterruptedException {
        JsonObject body = new JsonObject();
        body.addProperty("note", content == null ? "" : content);

        HttpRequest request = HttpRequest.newBuilder(URI.create(noteEndpoint))
                .header("Content-Type", "application/json")
                .header("Authorization", buildAuthorizationHeader())
                .PUT(HttpRequest.BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("更新远程便签失败，HTTP " + response.statusCode());
        }
    }

    private String buildAuthorizationHeader() throws IOException {
        if (token == null || token.isBlank()) {
            throw new IOException("当前未登录");
        }
        return "Bearer " + token;
    }
}
