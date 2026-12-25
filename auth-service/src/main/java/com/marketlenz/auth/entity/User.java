package com.marketlenz.auth.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users_info")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "user_email", nullable = false, unique = true)
    private String userEmail;
    @Column(name = "user_password", nullable = false)
    private String userPassword;
    @Column(name = "user_name", nullable = false)
    private String userName;
    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getUserId() {
        return userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String v) {
        userEmail = v;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String v) {
        userPassword = v;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String v) {
        userName = v;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
