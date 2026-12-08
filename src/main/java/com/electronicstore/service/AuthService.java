package com.electronicstore.service;

import com.electronicstore.model.RegisterForm;
import com.electronicstore.model.User;
import com.electronicstore.model.UserSession;
import com.electronicstore.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service xu ly nghiep vu dang ky va dang nhap tai khoan.
 */
@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       MessageSource messageSource) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    /**
     * Kiem tra nghiep vu bo sung phia server cho form dang ky:
     * - Dinh dang email hop le
     * - Email khong trung
     * - Username khong chua khoang trang va khong trung
     * - Mat khau toi thieu 8 ky tu
     * - Mat khau xac nhan trung khop
     */
    public void validateRegistration(RegisterForm form, BindingResult bindingResult) {
        String email = safeTrim(form.getEmail());
        String username = safeTrim(form.getUsername());
        String password = form.getPassword();
        String confirmPassword = form.getConfirmPassword();

        if (!email.isEmpty()) {
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                bindingResult.rejectValue("email", "validation.email.invalid",
                        getMessage("validation.email.invalid"));
            } else if (userRepository.existsByEmailIgnoreCase(email)) {
                bindingResult.rejectValue("email", "validation.email.exists",
                        getMessage("validation.email.exists"));
            }
        }

        if (!username.isEmpty()) {
            if (username.contains(" ")) {
                bindingResult.rejectValue("username", "validation.username.spaces",
                        getMessage("validation.username.spaces"));
            } else if (userRepository.existsByUsernameIgnoreCase(username)) {
                bindingResult.rejectValue("username", "validation.username.exists",
                        getMessage("validation.username.exists"));
            }
        }

        if (password != null && !password.isBlank() && password.length() < MIN_PASSWORD_LENGTH) {
            bindingResult.rejectValue("password", "validation.password.size",
                    getMessage("validation.password.size"));
        }

        if (password != null && confirmPassword != null
                && !password.isBlank() && !confirmPassword.isBlank()
                && !password.equals(confirmPassword)) {
            bindingResult.rejectValue("confirmPassword", "validation.confirmPassword.mismatch",
                    getMessage("validation.confirmPassword.mismatch"));
        }
    }

    /**
     * Ma hoa mat khau bang BCrypt va luu tai khoan moi vao file JSON.
     */
    public User register(RegisterForm form) {
        String fullName = safeTrim(form.getFullName());
        String email = safeTrim(form.getEmail());
        String username = safeTrim(form.getUsername());
        String password = form.getPassword();
        String confirmPassword = form.getConfirmPassword();

        if (fullName.isEmpty() || email.isEmpty() || username.isEmpty()
                || password == null || password.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()) {
            throw new IllegalArgumentException(getMessage("validation.summary"));
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(getMessage("validation.email.invalid"));
        }
        if (username.contains(" ")) {
            throw new IllegalArgumentException(getMessage("validation.username.spaces"));
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(getMessage("validation.password.size"));
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(getMessage("validation.confirmPassword.mismatch"));
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(getMessage("validation.email.exists"));
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException(getMessage("validation.username.exists"));
        }

        String hashedPassword = passwordEncoder.encode(password);
        User newUser = new User(
                null,
                fullName,
                email,
                username,
                hashedPassword,
                LocalDateTime.now()
        );
        return userRepository.save(newUser);
    }

    /**
     * Xac thuc dang nhap bang username hoac email va so sanh mat khau BCrypt.
     */
    public Optional<UserSession> authenticate(String usernameOrEmail, String rawPassword) {
        if (usernameOrEmail == null || usernameOrEmail.isBlank()
                || rawPassword == null || rawPassword.isBlank()) {
            return Optional.empty();
        }

        return userRepository.findByUsernameOrEmailIgnoreCase(usernameOrEmail.trim())
                .filter(user -> user.getPassword() != null
                        && passwordEncoder.matches(rawPassword, user.getPassword()))
                .map(UserSession::fromUser);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, code, LocaleContextHolder.getLocale());
    }
}
