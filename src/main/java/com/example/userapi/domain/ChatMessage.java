package com.example.userapi.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150)
    private String userEmail;

    @Lob
    @Column(nullable = false)
    private String prompt;

    @Lob
    @Column(nullable = false)
    private String response;

    @Column(nullable = false, updatable = false)
    private Instant createdDate;

    protected ChatMessage() {
    }

    public ChatMessage(String userEmail, String prompt, String response) {
        this.userEmail = userEmail;
        this.prompt = prompt;
        this.response = response;
    }

    @PrePersist
    void onCreate() {
        this.createdDate = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getResponse() {
        return response;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }
}
