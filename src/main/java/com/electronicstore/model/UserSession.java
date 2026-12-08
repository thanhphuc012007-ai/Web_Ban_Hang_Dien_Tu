package com.electronicstore.model;

import java.io.Serializable;

/**
 * Thong tin an toan cua nguoi dung luu trong HttpSession sau khi dang nhap.
 * Khong chua password hash.
 */
public class UserSession implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String fullName;
    private final String email;
    private final String username;

    public UserSession(Long id, String fullName, String email, String username) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.username = username;
    }

    public static UserSession fromUser(User user) {
        return new UserSession(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getUsername()
        );
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }
}
