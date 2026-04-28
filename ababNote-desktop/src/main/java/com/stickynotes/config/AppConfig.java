package com.stickynotes.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 统一读取桌面端运行配置。
 * 当前主要用于管理远程便签接口地址和自动同步间隔。
 */
public class AppConfig {
    private static final String CONFIG_FILE = "/app.properties";
    private static final String DEFAULT_NOTE_URL = "http://127.0.0.1:8080/note";
    private static final String DEFAULT_NOTE_WS_URL = "ws://127.0.0.1:8080/ws/note";
    private static final String DEFAULT_LOGIN_URL = "http://127.0.0.1:8080/auth/login";
    private static final String DEFAULT_REGISTER_URL = "http://127.0.0.1:8080/auth/register";
    private static final String DEFAULT_CHANGE_PASSWORD_URL = "http://127.0.0.1:8080/auth/change-password";
    private static final int DEFAULT_SYNC_INTERVAL_MS = 30000;

    private final Properties properties = new Properties();

    /**
     * 从 classpath 下的 app.properties 加载配置。
     * 如果配置文件不存在或读取失败，则回退到默认值。
     */
    public AppConfig() {
        try (InputStream inputStream = AppConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException e) {
            System.err.println("读取应用配置失败，使用默认配置: " + e.getMessage());
        }
    }

    /**
     * 获取远程便签接口地址。
     *
     * @return 远程 /note 接口完整地址
     */
    public String getRemoteNoteUrl() {
        return properties.getProperty("remote.note.url", DEFAULT_NOTE_URL);
    }

    public String getRemoteNoteWsUrl() {
        return properties.getProperty("remote.note.ws.url", DEFAULT_NOTE_WS_URL);
    }

    public String getLoginUrl() {
        return properties.getProperty("remote.login.url", DEFAULT_LOGIN_URL);
    }

    public String getRegisterUrl() {
        return properties.getProperty("remote.register.url", DEFAULT_REGISTER_URL);
    }

    public String getChangePasswordUrl() {
        return properties.getProperty("remote.change-password.url", DEFAULT_CHANGE_PASSWORD_URL);
    }

    /**
     * 获取自动同步轮询间隔。
     *
     * @return 同步间隔，单位毫秒
     */
    public int getSyncIntervalMs() {
        String value = properties.getProperty("sync.interval.ms");
        if (value == null || value.isBlank()) {
            return DEFAULT_SYNC_INTERVAL_MS;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return DEFAULT_SYNC_INTERVAL_MS;
        }
    }
}
