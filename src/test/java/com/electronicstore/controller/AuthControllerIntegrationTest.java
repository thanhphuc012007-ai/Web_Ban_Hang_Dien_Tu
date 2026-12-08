package com.electronicstore.controller;

import com.electronicstore.model.User;
import com.electronicstore.model.UserSession;
import com.electronicstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
@DisplayName("AuthController Integration Tests (Đăng ký & Đăng nhập)")
class AuthControllerIntegrationTest {

    @TempDir
    static Path tempDir;

    private static Path tempUsersFile;

    @DynamicPropertySource
    static void registerDynamicProperties(DynamicPropertyRegistry registry) {
        tempUsersFile = tempDir.resolve("test-users.json");
        registry.add("app.users.file", () -> tempUsersFile.toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void resetUsersStorage() throws IOException {
        Files.writeString(tempUsersFile, "[]", StandardCharsets.UTF_8);
        userRepository.init();
    }

    private void performValidRegister(String fullName, String email, String username, String password) throws Exception {
        mockMvc.perform(post("/register")
                        .param("fullName", fullName)
                        .param("email", email)
                        .param("username", username)
                        .param("password", password)
                        .param("confirmPassword", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Nested
    @DisplayName("Trang & Luồng Đăng ký (/register)")
    class RegisterFlowTests {

        @Test
        @DisplayName("GET /register hiển thị trang đăng ký cho khách")
        void showRegisterPage_guest_returnsRegisterView() throws Exception {
            mockMvc.perform(get("/register"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeExists("registerForm", "categories"));
        }

        @Test
        @DisplayName("GET /register chuyển hướng về trang chủ nếu đã đăng nhập")
        void showRegisterPage_loggedInUser_redirectsHome() throws Exception {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute(HomeController.SESSION_USER_KEY,
                    new UserSession(1L, "Nguyễn Văn An", "an@example.com", "nguyenvanan"));

            mockMvc.perform(get("/register").session(session))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"));
        }

        @Test
        @DisplayName("TC1: Đăng ký hợp lệ lưu user (BCrypt) vào JSON và redirect /login")
        void processRegister_validInput_savesUserWithBcryptAndRedirectsToLogin() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "Nguyễn Văn An")
                            .param("email", "an.nguyen@example.com")
                            .param("username", "nguyenvanan")
                            .param("password", "Secret123")
                            .param("confirmPassword", "Secret123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"))
                    .andExpect(flash().attributeExists("successMessage"));

            List<User> users = userRepository.findAll();
            assertThat(users).hasSize(1);
            User saved = users.get(0);
            assertThat(saved.getFullName()).isEqualTo("Nguyễn Văn An");
            assertThat(saved.getEmail()).isEqualTo("an.nguyen@example.com");
            assertThat(saved.getUsername()).isEqualTo("nguyenvanan");
            assertThat(saved.getPassword()).startsWith("$2");
            assertThat(passwordEncoder.matches("Secret123", saved.getPassword())).isTrue();
        }

        @Test
        @DisplayName("TC2: Đăng ký email đã tồn tại báo lỗi trùng email và giữ lại form")
        void processRegister_duplicateEmail_returnsRegisterWithFieldError() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            mockMvc.perform(post("/register")
                            .param("fullName", "Người Dùng Khác")
                            .param("email", "AN.NGUYEN@example.com")
                            .param("username", "otheruser")
                            .param("password", "Secret123")
                            .param("confirmPassword", "Secret123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "email"))
                    .andExpect(model().attribute("registerForm", allOf(
                            hasProperty("fullName", is("Người Dùng Khác")),
                            hasProperty("email", is("AN.NGUYEN@example.com")),
                            hasProperty("username", is("otheruser")),
                            hasProperty("password", is("")),
                            hasProperty("confirmPassword", is(""))
                    )))
                    .andExpect(model().attributeExists("errorMessage"));

            assertThat(userRepository.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("TC3: Đăng ký username đã tồn tại báo lỗi trùng username")
        void processRegister_duplicateUsername_returnsRegisterWithFieldError() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            mockMvc.perform(post("/register")
                            .param("fullName", "Người Dùng Khác")
                            .param("email", "other@example.com")
                            .param("username", "NguyenVanAn")
                            .param("password", "Secret123")
                            .param("confirmPassword", "Secret123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "username"))
                    .andExpect(model().attributeExists("errorMessage"));

            assertThat(userRepository.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("TC4: Đăng ký thiếu thông tin bắt buộc báo lỗi validation ở tất cả các trường")
        void processRegister_blankFields_returnsRegisterWithAllFieldErrors() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "")
                            .param("email", "")
                            .param("username", "")
                            .param("password", "")
                            .param("confirmPassword", ""))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors(
                            "registerForm", "fullName", "email", "username", "password", "confirmPassword"))
                    .andExpect(model().attributeExists("errorMessage"));

            assertThat(userRepository.findAll()).isEmpty();
        }

        @Test
        @DisplayName("TC5: Đăng ký email sai định dạng báo lỗi ở field email")
        void processRegister_invalidEmail_returnsRegisterWithEmailError() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "Nguyễn Văn An")
                            .param("email", "sai-dinh-dang")
                            .param("username", "nguyenvanan")
                            .param("password", "Secret123")
                            .param("confirmPassword", "Secret123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "email"));
        }

        @Test
        @DisplayName("Đăng ký username chứa khoảng trắng báo lỗi ở field username")
        void processRegister_usernameWithSpaces_returnsRegisterWithUsernameError() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "Nguyễn Văn An")
                            .param("email", "an@example.com")
                            .param("username", "nguyen van an")
                            .param("password", "Secret123")
                            .param("confirmPassword", "Secret123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "username"));
        }

        @Test
        @DisplayName("TC6: Đăng ký mật khẩu dưới 8 ký tự báo lỗi ở field password")
        void processRegister_shortPassword_returnsRegisterWithPasswordError() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "Nguyễn Văn An")
                            .param("email", "an@example.com")
                            .param("username", "nguyenvanan")
                            .param("password", "1234567")
                            .param("confirmPassword", "1234567"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "password"));
        }

        @Test
        @DisplayName("TC7: Xác nhận mật khẩu không trùng khớp báo lỗi ở field confirmPassword và xóa mật khẩu trên form")
        void processRegister_mismatchedConfirmPassword_returnsRegisterAndClearsPasswords() throws Exception {
            mockMvc.perform(post("/register")
                            .param("fullName", "Nguyễn Văn An")
                            .param("email", "an@example.com")
                            .param("username", "nguyenvanan")
                            .param("password", "Secret123")
                            .param("confirmPassword", "WrongConfirm"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("register"))
                    .andExpect(model().attributeHasFieldErrors("registerForm", "confirmPassword"))
                    .andExpect(model().attribute("registerForm", allOf(
                            hasProperty("fullName", is("Nguyễn Văn An")),
                            hasProperty("email", is("an@example.com")),
                            hasProperty("username", is("nguyenvanan")),
                            hasProperty("password", is("")),
                            hasProperty("confirmPassword", is(""))
                    )));
        }
    }

    @Nested
    @DisplayName("Trang & Luồng Đăng nhập / Đăng xuất (/login, /logout)")
    class LoginFlowTests {

        @Test
        @DisplayName("GET /login hiển thị trang đăng nhập cho khách")
        void showLoginPage_guest_returnsLoginView() throws Exception {
            mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"))
                    .andExpect(model().attributeExists("loginForm", "categories"));
        }

        @Test
        @DisplayName("GET /login chuyển hướng về trang chủ nếu đã đăng nhập")
        void showLoginPage_loggedInUser_redirectsHome() throws Exception {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute(HomeController.SESSION_USER_KEY,
                    new UserSession(1L, "Nguyễn Văn An", "an@example.com", "nguyenvanan"));

            mockMvc.perform(get("/login").session(session))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"));
        }

        @Test
        @DisplayName("Đăng nhập thiếu username/email hoặc mật khẩu báo lỗi validation")
        void processLogin_blankFields_returnsLoginWithFieldErrors() throws Exception {
            mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "")
                            .param("password", ""))
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"))
                    .andExpect(model().attributeHasFieldErrors("loginForm", "usernameOrEmail", "password"))
                    .andExpect(model().attributeExists("errorMessage"));
        }

        @Test
        @DisplayName("TC8: Đăng nhập đúng bằng username tạo HttpSession và chuyển hướng về trang chủ")
        void processLogin_validUsername_createsSessionAndRedirectsHome() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            MvcResult loginResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "nguyenvanan")
                            .param("password", "Secret123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"))
                    .andExpect(flash().attributeExists("successMessage"))
                    .andReturn();

            MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
            assertThat(session).isNotNull();
            Object sessionAttr = session.getAttribute(HomeController.SESSION_USER_KEY);
            assertThat(sessionAttr).isInstanceOf(UserSession.class);
            UserSession userSession = (UserSession) sessionAttr;
            assertThat(userSession.getUsername()).isEqualTo("nguyenvanan");
            assertThat(userSession.getFullName()).isEqualTo("Nguyễn Văn An");

            mockMvc.perform(get("/").session(session))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Nguyễn Văn An")));
        }

        @Test
        @DisplayName("TC9: Đăng nhập sai mật khẩu hoặc tài khoản chưa đăng ký báo lỗi và không tạo session")
        void processLogin_wrongPasswordOrUnknownUser_returnsLoginWithError() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            MvcResult wrongPassResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "nguyenvanan")
                            .param("password", "WrongPassword"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"))
                    .andExpect(model().attributeExists("errorMessage"))
                    .andExpect(model().attribute("loginForm", allOf(
                            hasProperty("usernameOrEmail", is("nguyenvanan")),
                            hasProperty("password", is(""))
                    )))
                    .andReturn();

            assertThat(wrongPassResult.getRequest().getSession(false)).isNull();

            MvcResult unknownResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "chuadangky")
                            .param("password", "Secret123"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"))
                    .andExpect(model().attributeExists("errorMessage"))
                    .andReturn();

            assertThat(unknownResult.getRequest().getSession(false)).isNull();
        }

        @Test
        @DisplayName("TC10: Đăng nhập bằng email (không phân biệt hoa thường) thành công")
        void processLogin_validEmail_createsSessionAndRedirectsHome() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            MvcResult loginResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "AN.NGUYEN@example.com")
                            .param("password", "Secret123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"))
                    .andReturn();

            MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
            assertThat(session).isNotNull();
            UserSession userSession = (UserSession) session.getAttribute(HomeController.SESSION_USER_KEY);
            assertThat(userSession.getEmail()).isEqualTo("an.nguyen@example.com");
        }

        @Test
        @DisplayName("TC11: Đăng xuất hủy HttpSession và chuyển hướng về trang chủ")
        void logout_invalidatesSessionAndRedirectsHome() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            MvcResult loginResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "nguyenvanan")
                            .param("password", "Secret123"))
                    .andExpect(status().is3xxRedirection())
                    .andReturn();

            MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
            assertThat(session).isNotNull();

            mockMvc.perform(post("/logout").session(session))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"))
                    .andExpect(flash().attributeExists("successMessage"));

            assertThat(session.isInvalid()).isTrue();
        }

        @Test
        @DisplayName("TC12: Tái nạp repository từ file JSON vẫn đăng nhập bình thường với tài khoản cũ")
        void login_afterRepositoryReload_succeeds() throws Exception {
            performValidRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123");

            // Gia lap khoi dong lai ung dung bang cach doc lai tu file JSON
            userRepository.init();

            MvcResult loginResult = mockMvc.perform(post("/login")
                            .param("usernameOrEmail", "nguyenvanan")
                            .param("password", "Secret123"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/"))
                    .andReturn();

            MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
            assertThat(session).isNotNull();
            assertThat(session.getAttribute(HomeController.SESSION_USER_KEY)).isNotNull();
        }
    }
}
