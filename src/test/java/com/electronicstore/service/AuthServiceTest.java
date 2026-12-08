package com.electronicstore.service;

import com.electronicstore.model.RegisterForm;
import com.electronicstore.model.User;
import com.electronicstore.model.UserSession;
import com.electronicstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        authService = new AuthService(userRepository, passwordEncoder, messageSource);
    }

    private RegisterForm buildValidRegisterForm() {
        RegisterForm form = new RegisterForm();
        form.setFullName("  Nguyễn Văn An  ");
        form.setEmail("  an.nguyen@example.com  ");
        form.setUsername("  nguyenvanan  ");
        form.setPassword("Secret123");
        form.setConfirmPassword("Secret123");
        return form;
    }

    @Nested
    @DisplayName("Đăng ký tài khoản (Register)")
    class RegisterTests {

        @Test
        @DisplayName("Đăng ký hợp lệ: trim input, mã hóa BCrypt và lưu user")
        void register_validForm_encodesPasswordAndSavesUser() {
            RegisterForm form = buildValidRegisterForm();
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(false);
            when(userRepository.existsByUsernameIgnoreCase("nguyenvanan")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(1L);
                return user;
            });

            User savedUser = authService.register(form);

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(userCaptor.capture());
            User captured = userCaptor.getValue();

            assertThat(savedUser.getId()).isEqualTo(1L);
            assertThat(captured.getFullName()).isEqualTo("Nguyễn Văn An");
            assertThat(captured.getEmail()).isEqualTo("an.nguyen@example.com");
            assertThat(captured.getUsername()).isEqualTo("nguyenvanan");
            assertThat(captured.getPassword()).isNotEqualTo("Secret123");
            assertThat(captured.getPassword()).startsWith("$2");
            assertThat(passwordEncoder.matches("Secret123", captured.getPassword())).isTrue();
            assertThat(captured.getCreatedAt()).isNotNull();
        }

        @Test
        @DisplayName("validateRegistration: form hợp lệ không phát sinh lỗi")
        void validateRegistration_validForm_hasNoErrors() {
            RegisterForm form = buildValidRegisterForm();
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(false);
            when(userRepository.existsByUsernameIgnoreCase("nguyenvanan")).thenReturn(false);

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasErrors()).isFalse();
        }

        @ParameterizedTest
        @ValueSource(strings = {"abc", "abc@", "@domain.com", "user@domain", "user name@domain.com"})
        @DisplayName("validateRegistration: email sai định dạng bị gắn lỗi ở field email")
        void validateRegistration_invalidEmail_addsEmailError(String invalidEmail) {
            RegisterForm form = buildValidRegisterForm();
            form.setEmail(invalidEmail);
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("email")).isTrue();
            assertThat(bindingResult.getFieldError("email").getCode()).isEqualTo("validation.email.invalid");
        }

        @Test
        @DisplayName("validateRegistration: email đã tồn tại bị gắn lỗi trùng email")
        void validateRegistration_duplicateEmail_addsEmailExistsError() {
            RegisterForm form = buildValidRegisterForm();
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(true);
            when(userRepository.existsByUsernameIgnoreCase("nguyenvanan")).thenReturn(false);

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("email")).isTrue();
            assertThat(bindingResult.getFieldError("email").getCode()).isEqualTo("validation.email.exists");
        }

        @Test
        @DisplayName("validateRegistration: username chứa khoảng trắng bị gắn lỗi")
        void validateRegistration_usernameWithSpaces_addsUsernameError() {
            RegisterForm form = buildValidRegisterForm();
            form.setUsername("nguyen van an");
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("username")).isTrue();
            assertThat(bindingResult.getFieldError("username").getCode()).isEqualTo("validation.username.spaces");
        }

        @Test
        @DisplayName("validateRegistration: username đã tồn tại bị gắn lỗi trùng username")
        void validateRegistration_duplicateUsername_addsUsernameExistsError() {
            RegisterForm form = buildValidRegisterForm();
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(false);
            when(userRepository.existsByUsernameIgnoreCase("nguyenvanan")).thenReturn(true);

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("username")).isTrue();
            assertThat(bindingResult.getFieldError("username").getCode()).isEqualTo("validation.username.exists");
        }

        @Test
        @DisplayName("validateRegistration: mật khẩu dưới 8 ký tự bị gắn lỗi")
        void validateRegistration_shortPassword_addsPasswordSizeError() {
            RegisterForm form = buildValidRegisterForm();
            form.setPassword("1234567");
            form.setConfirmPassword("1234567");
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("password")).isTrue();
            assertThat(bindingResult.getFieldError("password").getCode()).isEqualTo("validation.password.size");
        }

        @Test
        @DisplayName("validateRegistration: xác nhận mật khẩu không khớp bị gắn lỗi")
        void validateRegistration_passwordMismatch_addsConfirmPasswordError() {
            RegisterForm form = buildValidRegisterForm();
            form.setConfirmPassword("Different123");
            BindingResult bindingResult = new BeanPropertyBindingResult(form, "registerForm");

            authService.validateRegistration(form, bindingResult);

            assertThat(bindingResult.hasFieldErrors("confirmPassword")).isTrue();
            assertThat(bindingResult.getFieldError("confirmPassword").getCode())
                    .isEqualTo("validation.confirmPassword.mismatch");
        }

        @Test
        @DisplayName("register: thiếu thông tin bắt buộc ném IllegalArgumentException và không lưu")
        void register_blankFullName_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            form.setFullName("   ");

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: email sai định dạng ném IllegalArgumentException và không lưu")
        void register_invalidEmail_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            form.setEmail("invalid-email");

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: username có khoảng trắng ném IllegalArgumentException")
        void register_usernameWithSpaces_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            form.setUsername("an nguyen");

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: mật khẩu dưới 8 ký tự ném IllegalArgumentException")
        void register_shortPassword_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            form.setPassword("short");
            form.setConfirmPassword("short");

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: mật khẩu xác nhận sai ném IllegalArgumentException")
        void register_mismatchedConfirmPassword_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            form.setConfirmPassword("Mismatch123");

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: email trùng ném IllegalArgumentException")
        void register_duplicateEmail_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("register: username trùng ném IllegalArgumentException")
        void register_duplicateUsername_throwsException() {
            RegisterForm form = buildValidRegisterForm();
            when(userRepository.existsByEmailIgnoreCase("an.nguyen@example.com")).thenReturn(false);
            when(userRepository.existsByUsernameIgnoreCase("nguyenvanan")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(form))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Đăng nhập (Authenticate)")
    class AuthenticateTests {

        private User createSampleUser() {
            return new User(
                    10L,
                    "Nguyễn Văn An",
                    "an.nguyen@example.com",
                    "nguyenvanan",
                    passwordEncoder.encode("Secret123"),
                    LocalDateTime.now()
            );
        }

        @Test
        @DisplayName("Đăng nhập đúng bằng username (có khoảng trắng hai đầu) trả về UserSession")
        void authenticate_validUsernameAndPassword_returnsUserSession() {
            User user = createSampleUser();
            when(userRepository.findByUsernameOrEmailIgnoreCase("nguyenvanan")).thenReturn(Optional.of(user));

            Optional<UserSession> result = authService.authenticate("  nguyenvanan  ", "Secret123");

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(10L);
            assertThat(result.get().getFullName()).isEqualTo("Nguyễn Văn An");
            assertThat(result.get().getEmail()).isEqualTo("an.nguyen@example.com");
            assertThat(result.get().getUsername()).isEqualTo("nguyenvanan");
        }

        @Test
        @DisplayName("Đăng nhập đúng bằng email trả về UserSession")
        void authenticate_validEmailAndPassword_returnsUserSession() {
            User user = createSampleUser();
            when(userRepository.findByUsernameOrEmailIgnoreCase("an.nguyen@example.com"))
                    .thenReturn(Optional.of(user));

            Optional<UserSession> result = authService.authenticate("an.nguyen@example.com", "Secret123");

            assertThat(result).isPresent();
            assertThat(result.get().getUsername()).isEqualTo("nguyenvanan");
        }

        @Test
        @DisplayName("Đăng nhập sai mật khẩu trả về Optional.empty()")
        void authenticate_wrongPassword_returnsEmpty() {
            User user = createSampleUser();
            when(userRepository.findByUsernameOrEmailIgnoreCase("nguyenvanan")).thenReturn(Optional.of(user));

            Optional<UserSession> result = authService.authenticate("nguyenvanan", "WrongPass123");

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Đăng nhập tài khoản chưa đăng ký trả về Optional.empty()")
        void authenticate_unknownUser_returnsEmpty() {
            when(userRepository.findByUsernameOrEmailIgnoreCase("unknown")).thenReturn(Optional.empty());

            Optional<UserSession> result = authService.authenticate("unknown", "Secret123");

            assertThat(result).isEmpty();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Đăng nhập với username/email rỗng hoặc null trả về Optional.empty()")
        void authenticate_blankUsernameOrEmail_returnsEmpty(String usernameOrEmail) {
            Optional<UserSession> result = authService.authenticate(usernameOrEmail, "Secret123");

            assertThat(result).isEmpty();
            verify(userRepository, never()).findByUsernameOrEmailIgnoreCase(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Đăng nhập với mật khẩu rỗng hoặc null trả về Optional.empty()")
        void authenticate_blankPassword_returnsEmpty(String rawPassword) {
            Optional<UserSession> result = authService.authenticate("nguyenvanan", rawPassword);

            assertThat(result).isEmpty();
            verify(userRepository, never()).findByUsernameOrEmailIgnoreCase(any());
        }

        @Test
        @DisplayName("Đăng nhập khi mật khẩu lưu trữ bị null trả về Optional.empty()")
        void authenticate_nullStoredPassword_returnsEmpty() {
            User user = new User(11L, "Test", "t@example.com", "tester", null, LocalDateTime.now());
            when(userRepository.findByUsernameOrEmailIgnoreCase("tester")).thenReturn(Optional.of(user));

            Optional<UserSession> result = authService.authenticate("tester", "Secret123");

            assertThat(result).isEmpty();
        }
    }
}
