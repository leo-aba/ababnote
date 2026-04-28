package com.stickynotes.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.stickynotes.model.UserSession;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SessionStorage {
    private static final String NOTES_DIR = "notes";
    private static final Path SESSION_FILE = Paths.get(NOTES_DIR, "session.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public UserSession load() {
        if (!Files.exists(SESSION_FILE)) {
            return null;
        }

        try (Reader reader = Files.newBufferedReader(SESSION_FILE)) {
            return gson.fromJson(reader, UserSession.class);
        } catch (Exception e) {
            clear();
            return null;
        }
    }

    public void save(UserSession session) {
        if (session == null) {
            clear();
            return;
        }

        try {
            Files.createDirectories(Paths.get(NOTES_DIR));
            try (Writer writer = Files.newBufferedWriter(SESSION_FILE)) {
                gson.toJson(session, writer);
            }
        } catch (IOException e) {
            System.err.println("保存登录会话失败: " + e.getMessage());
        }
    }

    public void clear() {
        try {
            Files.deleteIfExists(SESSION_FILE);
        } catch (IOException e) {
            System.err.println("清理登录会话失败: " + e.getMessage());
        }
    }
}
