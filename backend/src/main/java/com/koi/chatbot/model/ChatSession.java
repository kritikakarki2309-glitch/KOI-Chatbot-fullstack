package com.koi.chatbot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_sessions")
public class ChatSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The KOI student email or ID
    @Column(nullable = false)
    private String userId;

    // When the session started
    @Column(nullable = false)
    private LocalDateTime startedAt;

    public ChatSession() {
        // Default constructor required by JPA
    }

    public ChatSession(String userId, LocalDateTime startedAt) {
        this.userId = userId;
        this.startedAt = startedAt;
    }

    // ---------- GETTERS ----------

    public Long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    // ---------- SETTERS ----------

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
}
