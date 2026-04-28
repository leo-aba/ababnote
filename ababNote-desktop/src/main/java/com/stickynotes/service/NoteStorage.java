package com.stickynotes.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.stickynotes.model.Note;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * 负责桌面端本地便签持久化。
 * 当前仍然保留本地 JSON 文件，用来保存窗口状态和正文缓存；
 * 正文在保存时也会同步到远程接口。
 */
public class NoteStorage {
    private static final String NOTES_DIR = "notes";
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    
    private final RemoteNoteService remoteNoteService;
    private final String storageId;
    private List<Note> notes;
    
    /**
     * 使用默认远程服务初始化本地存储。
     */
    public NoteStorage() {
        this(new RemoteNoteService(), 0);
    }

    /**
     * 使用指定远程服务初始化本地存储。
     *
     * @param remoteNoteService 远程正文服务
     */
    public NoteStorage(RemoteNoteService remoteNoteService, int userId) {
        this.remoteNoteService = remoteNoteService;
        this.storageId = "user-" + userId;
        createNotesDirectory();
        loadAllNotes();
        syncContentFromRemote();
    }
    
    /**
     * 创建本地便签目录。
     */
    private void createNotesDirectory() {
        try {
            Files.createDirectories(Paths.get(NOTES_DIR));
        } catch (IOException e) {
            System.err.println("无法创建便签目录: " + e.getMessage());
        }
    }
    
    /**
     * 加载本地所有便签文件到内存。
     */
    private void loadAllNotes() {
        notes = new ArrayList<>();
        Path file = Paths.get(getNoteFilename());
        if (!Files.exists(file)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(file)) {
            Note note = gson.fromJson(reader, Note.class);
            if (note != null) {
                note.setId(storageId);
                notes.add(note);
            }
        } catch (IOException e) {
            System.err.println("读取便签目录失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("加载便签失败: " + file.getFileName() + " - " + e.getMessage());
        }
    }
    
    /**
     * 获取当前所有本地便签副本。
     *
     * @return 本地便签列表副本
     */
    public List<Note> getAllNotes() {
        return new ArrayList<>(notes);
    }
    
    /**
     * 按 id 查找本地便签。
     *
     * @param id 便签 id
     * @return 找到的便签；找不到时返回 null
     */
    public Note getNote(String id) {
        return notes.stream()
                .filter(note -> note.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 保存便签到本地，并同步正文到远程接口。
     *
     * @param note 要保存的便签
     */
    public void saveNote(Note note) {
        saveNote(note, false);
    }

    /**
     * 保存便签到本地，可选择是否跳过远程同步。
     *
     * @param note 要保存的便签
     * @param localOnly 为 true 时只保存到本地，不更新远程正文
     */
    public void saveNote(Note note, boolean localOnly) {
        note.updateTimestamp();
        upsertNote(note);
        persistNote(note);

        if (!localOnly) {
            try {
                remoteNoteService.updateContent(note.getContent());
            } catch (Exception e) {
                System.err.println("同步远程便签失败: " + e.getMessage());
            }
        }
    }

    /**
     * 启动时尝试从远程接口同步正文到本地缓存。
     * 远程不可用时保留本地内容，不中断程序启动。
     */
    private void syncContentFromRemote() {
        try {
            String remoteContent = remoteNoteService.fetchContent();
            Note note = notes.isEmpty() ? new Note() : notes.get(0);
            note.setId(storageId);
            note.setContent(remoteContent);
            upsertNote(note);
            persistNote(note);
        } catch (Exception e) {
            System.err.println("读取远程便签失败，继续使用本地内容: " + e.getMessage());
        }
    }

    /**
     * 将便签更新到内存列表中。
     *
     * @param note 要插入或替换的便签
     */
    private void upsertNote(Note note) {
        int index = -1;
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId().equals(note.getId())) {
                index = i;
                break;
            }
        }
        
        if (index != -1) {
            notes.set(index, note);
        } else {
            notes.add(note);
        }
    }

    /**
     * 将指定便签写入本地 JSON 文件。
     *
     * @param note 要持久化的便签
     */
    private void persistNote(Note note) {
        note.setId(storageId);
        try (Writer writer = Files.newBufferedWriter(Paths.get(getNoteFilename()))) {
            gson.toJson(note, writer);
        } catch (IOException e) {
            System.err.println("保存便签失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除指定 id 的本地便签文件及内存数据。
     *
     * @param id 便签 id
     */
    public void deleteNote(String id) {
        notes.removeIf(note -> note.getId().equals(id));
        
        try {
            Files.deleteIfExists(Paths.get(getNoteFilename()));
        } catch (IOException e) {
            System.err.println("删除便签文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除当前所有本地便签文件。
     */
    public void deleteAllNotes() {
        for (Note note : notes) {
            deleteNote(note.getId());
        }
    }

    private String getNoteFilename() {
        return NOTES_DIR + File.separator + storageId + ".json";
    }
}
