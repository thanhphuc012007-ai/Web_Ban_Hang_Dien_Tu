package com.electronicstore.model;

import java.time.LocalDateTime;

/**
 * Thuc the nguoi dung duoc luu tru trong file JSON (data/users.json).
 * Truong password luon luu chuoi da ma hoa BCrypt, khong bao gio luu plain text.
 */
public class User {

    private Long id;
    private String fullName;
    private String email;
    private String username;
    private String password;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(Long id, String fullName, String email, String username, String password, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
