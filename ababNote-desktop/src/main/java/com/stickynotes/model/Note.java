package com.stickynotes.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Note {
    private String id;
    private String title;
    private String content;
    private String color;
    private int x;
    private int y;
    private int width;
    private int height;
    private float opacity;
    private boolean alwaysOnTop;
    private String createdAt;
    private String updatedAt;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public Note() {
        this.id = java.util.UUID.randomUUID().toString();
        this.color = "#FFE5B4"; // 默认浅黄色
        this.width = 200;
        this.height = 150;
        this.opacity = 0.85f; // 默认透明度
        this.alwaysOnTop = false;
        this.createdAt = LocalDateTime.now().format(FORMATTER);
        this.updatedAt = this.createdAt;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    
    public float getOpacity() { return opacity; }
    public void setOpacity(float opacity) { this.opacity = opacity; }

    public boolean isAlwaysOnTop() { return alwaysOnTop; }
    public void setAlwaysOnTop(boolean alwaysOnTop) { this.alwaysOnTop = alwaysOnTop; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now().format(FORMATTER);
    }
    
    @Override
    public String toString() {
        return title != null && !title.isEmpty() ? title : "未命名便签";
    }
}
