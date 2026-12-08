package com.electronicstore.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Form Data Binding cho chuc nang dang ky tai khoan.
 * Ket hop Bean Validation (@NotBlank) va kiem tra nghiep vu chi tiet o AuthService.
 */
public class RegisterForm {

    @NotBlank(message = "{validation.fullName.blank}")
    private String fullName;

    @NotBlank(message = "{validation.email.blank}")
    private String email;

    @NotBlank(message = "{validation.username.blank}")
    private String username;

    @NotBlank(message = "{validation.password.blank}")
    private String password;

    @NotBlank(message = "{validation.confirmPassword.blank}")
    private String confirmPassword;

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

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
