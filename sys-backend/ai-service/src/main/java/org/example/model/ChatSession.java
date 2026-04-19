package org.example.model;

import java.time.LocalDateTime;

public class ChatSession {
    private String id;
    private String name;
    private boolean pinned;
    private LocalDateTime createdAt;

    public ChatSession() {
    }

    public ChatSession(String id, String name, boolean pinned, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.pinned = pinned;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
