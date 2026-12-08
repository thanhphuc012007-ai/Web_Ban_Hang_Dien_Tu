package com.electronicstore.e2e;

import com.electronicstore.repository.UserRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Tag("e2e")
@DisplayName("Auth Selenium E2E Tests (Chạy giao diện)")
class AuthSeleniumE2ETest {

    @TempDir
    static Path tempDir;

    private static Path tempUsersFile;
    private static WebDriver driver;
    private static WebDriverWait wait;

    @DynamicPropertySource
    static void registerDynamicProperties(DynamicPropertyRegistry registry) {
        tempUsersFile = tempDir.resolve("selenium-users.json");
        registry.add("app.users.file", () -> tempUsersFile.toString());
    }

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @BeforeAll
    static void setUpBrowser() throws IOException {
        configureCachedChromeDriverIfAvailable();

        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1440,1320",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--lang=vi"
        );

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    static void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void resetState() throws IOException {
        Files.writeString(tempUsersFile, "[]", StandardCharsets.UTF_8);
        userRepository.init();
        driver.manage().deleteAllCookies();
    }

    private static void configureCachedChromeDriverIfAvailable() throws IOException {
        String configuredDriver = System.getProperty("webdriver.chrome.driver");
        if (configuredDriver != null && !configuredDriver.isBlank()) {
            return;
        }
        Path cacheRoot = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "chromedriver");
        if (!Files.isDirectory(cacheRoot)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(cacheRoot, 4)) {
            Optional<Path> cachedExe = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equalsIgnoreCase("chromedriver.exe"))
                    .max(Comparator.comparing(Path::toString));
            cachedExe.ifPresent(path -> System.setProperty("webdriver.chrome.driver", path.toString()));
        }
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private void fillInput(By locator, String value) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(value);
    }

    private void submitRegister(String fullName, String email, String username, String password, String confirmPassword) {
        driver.get(url("/register"));
        fillInput(By.id("fullName"), fullName);
        fillInput(By.id("email"), email);
        fillInput(By.id("username"), username);
        fillInput(By.id("password"), password);
        fillInput(By.id("confirmPassword"), confirmPassword);
        driver.findElement(By.id("registerBtn")).click();
    }

    private void submitLogin(String usernameOrEmail, String password) {
        driver.get(url("/login"));
        fillInput(By.id("usernameOrEmail"), usernameOrEmail);
        fillInput(By.id("password"), password);
        driver.findElement(By.id("loginBtn")).click();
    }

    @Test
    @Order(1)
    @DisplayName("01 - Mở trang Đăng ký")
    void test01_openRegisterPage() {
        driver.get(url("/register"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("registerForm")));

        assertThat(driver.getTitle()).contains("Đăng ký");
    }

    @Test
    @Order(2)
    @DisplayName("02 - Đăng ký sai validation (thiếu tên, email sai, username có khoảng trắng, mật khẩu ngắn/không khớp)")
    void test02_registerValidationErrors() {
        submitRegister("", "email-khong-hop-le", "nguyen van an", "123", "456");

        WebElement errorAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("errorAlert")));
        List<WebElement> fieldErrors = driver.findElements(By.cssSelector(".field-error"));

        assertThat(errorAlert.isDisplayed()).isTrue();
        assertThat(fieldErrors).hasSize(5);
    }

    @Test
    @Order(3)
    @Tag("smoke")
    @DisplayName("03 - Đăng ký hợp lệ chuyển sang /login kèm thông báo thành công")
    void test03_registerSuccessRedirectLogin() {
        submitRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123", "Secret123");

        wait.until(ExpectedConditions.urlContains("/login"));
        WebElement successAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successAlert")));

        assertThat(successAlert.getText()).contains("Đăng ký tài khoản thành công");
        assertThat(userRepository.findAll()).hasSize(1);
    }

    @Test
    @Order(4)
    @DisplayName("04 - Đăng ký trùng Email và trùng Username hiển thị lỗi tương ứng")
    void test04_registerDuplicateEmailAndUsername() {
        submitRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123", "Secret123");
        wait.until(ExpectedConditions.urlContains("/login"));

        // Trùng email
        submitRegister("Trần Thị Bình", "an.nguyen@example.com", "tranthibinh", "Secret123", "Secret123");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("errorAlert")));
        assertThat(driver.findElement(By.cssSelector("#email ~ .field-error")).getText())
                .contains("Email này đã được đăng ký");

        // Trùng username
        submitRegister("Trần Thị Bình", "binh@example.com", "nguyenvanan", "Secret123", "Secret123");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("errorAlert")));
        assertThat(driver.findElement(By.cssSelector("#username ~ .field-error")).getText())
                .contains("Tên đăng nhập này đã tồn tại");
    }

    @Test
    @Order(5)
    @DisplayName("05 - Đăng nhập sai mật khẩu hiển thị thông báo lỗi")
    void test05_loginFailed() {
        submitRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123", "Secret123");
        wait.until(ExpectedConditions.urlContains("/login"));

        submitLogin("nguyenvanan", "WrongPass123");
        WebElement errorAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("errorAlert")));

        assertThat(errorAlert.getText()).contains("không chính xác");
    }

    @Test
    @Order(6)
    @Tag("smoke")
    @DisplayName("06 - Đăng nhập thành công bằng Username hiển thị tên người dùng trên trang chủ")
    void test06_loginWithUsernameSuccess() {
        submitRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123", "Secret123");
        wait.until(ExpectedConditions.urlContains("/login"));

        submitLogin("nguyenvanan", "Secret123");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("userGreeting")));

        assertThat(driver.getCurrentUrl()).endsWith("/");
        assertThat(driver.findElement(By.id("userGreeting")).getText()).contains("Nguyễn Văn An");
        assertThat(driver.findElement(By.id("logoutBtn")).isDisplayed()).isTrue();
    }

    @Test
    @Order(7)
    @Tag("smoke")
    @DisplayName("07 - Đăng nhập bằng Email và Đăng xuất quay về trạng thái khách")
    void test07_loginByEmailAndLogout() {
        submitRegister("Nguyễn Văn An", "an.nguyen@example.com", "nguyenvanan", "Secret123", "Secret123");
        wait.until(ExpectedConditions.urlContains("/login"));

        submitLogin("an.nguyen@example.com", "Secret123");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("userGreeting")));
        assertThat(driver.findElement(By.id("userGreeting")).getText()).contains("Nguyễn Văn An");

        driver.findElement(By.id("logoutBtn")).click();
        WebElement successAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("successAlert")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginLink")));

        assertThat(successAlert.getText()).contains("đăng xuất");
        assertThat(driver.findElement(By.id("registerLink")).isDisplayed()).isTrue();
    }
}
