package com.electronicstore.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Form Data Binding cho chuc nang dang nhap bang username hoac email.
 */
public class LoginForm {

    @NotBlank(message = "{auth.login.blank.username}")
    private String usernameOrEmail;

    @NotBlank(message = "{auth.login.blank.password}")
    private String password;

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
