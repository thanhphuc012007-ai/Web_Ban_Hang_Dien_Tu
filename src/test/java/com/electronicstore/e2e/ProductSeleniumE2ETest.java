package com.electronicstore.e2e;

import com.electronicstore.e2e.pages.AdminProductListPage;
import com.electronicstore.e2e.pages.HomeProductListPage;
import com.electronicstore.e2e.pages.ProductCreatePage;
import com.electronicstore.e2e.support.WebDriverFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Y4 - Thanh vien 4: Selenium CRUD (Create + Read/Search/Filter).
 * Su dung Page Object va WebDriverWait tuong minh.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Tag("e2e")
@DisplayName("Product Selenium E2E Tests (Y4 - Create & Read/Search/Filter)")
class ProductSeleniumE2ETest {

    private static final String CREATED_PRODUCT_NAME = "Loa Bluetooth Test Y4";
    private static final String CREATED_PRODUCT_CATEGORY = "Phụ kiện công nghệ";
    private static final String CREATED_PRODUCT_BRAND = "Sony";

    private static WebDriver driver;
    private static WebDriverWait wait;

    @LocalServerPort
    private int port;

    @BeforeAll
    static void setUpBrowser() {
        driver = WebDriverFactory.createChromeDriver();
        wait = WebDriverFactory.createWait(driver);
    }

    @AfterAll
    static void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private HomeProductListPage homePage() {
        return new HomeProductListPage(driver, wait, baseUrl());
    }

    private AdminProductListPage adminListPage() {
        return new AdminProductListPage(driver, wait, baseUrl());
    }

    private ProductCreatePage createPage() {
        return new ProductCreatePage(driver, wait, baseUrl());
    }

    @Test
    @Order(1)
    @Tag("smoke")
    @DisplayName("TC_Y4_01 - Doc danh sach san pham tren trang chu")
    void test01_readProductList() {
        HomeProductListPage home = homePage().openHome();

        assertThat(home.getProductCount()).isGreaterThanOrEqualTo(12);
        assertThat(home.getSectionCountText()).contains("sản phẩm");
        assertThat(home.getProductNames()).isNotEmpty();
    }

    @Test
    @Order(2)
    @Tag("smoke")
    @DisplayName("TC_Y4_02 - Tim kiem 'MacBook' tra ve ket qua dung")
    void test02_searchExistingProduct() {
        HomeProductListPage home = homePage().openHome().search("MacBook");

        List<String> names = home.getProductNames();
        assertThat(names).isNotEmpty();
        assertThat(names).anyMatch(name -> name.contains("MacBook"));
        assertThat(home.getProductCount()).isEqualTo(1);
    }

    @Test
    @Order(3)
    @DisplayName("TC_Y4_03 - Tim kiem khong ton tai hien thi empty state")
    void test03_searchNotExistingProduct() {
        HomeProductListPage home = homePage().openHome().search("SanPhamKhongTonTaiY4");

        assertThat(home.getProductCount()).isZero();
        assertThat(home.isSearchEmpty()).isTrue();
    }

    @Test
    @Order(4)
    @DisplayName("TC_Y4_04 - Tim kiem khong phan biet hoa thuong")
    void test04_searchCaseInsensitive() {
        HomeProductListPage home = homePage().openHome().search("macbook");

        assertThat(home.getProductNames()).anyMatch(name -> name.contains("MacBook"));
        assertThat(home.getProductCount()).isEqualTo(1);
    }

    @Test
    @Order(5)
    @DisplayName("TC_Y4_05 - Loc danh muc Laptop")
    void test05_filterByCategory() {
        HomeProductListPage home = homePage().openHome().filterByCategory("Laptop");

        List<String> categories = home.getProductCategories();
        assertThat(categories).isNotEmpty();
        assertThat(categories).allMatch("Laptop"::equals);
        assertThat(home.getProductCount()).isEqualTo(2);
    }

    @Test
    @Order(6)
    @DisplayName("TC_Y4_06 - Ket hop loc danh muc Tai nghe va tu khoa Sony")
    void test06_filterAndSearchTogether() {
        HomeProductListPage home = homePage().openWithFilterAndKeyword("Tai nghe", "Sony");

        assertThat(home.getProductCount()).isEqualTo(1);
        assertThat(home.getProductNames()).anyMatch(name -> name.contains("Sony"));
    }

    @Test
    @Order(7)
    @DisplayName("TC_Y4_07 - Mo form Create san pham")
    void test07_openCreateForm() {
        ProductCreatePage create = createPage().openCreate();

        assertThat(create.isFormVisible()).isTrue();
        assertThat(create.currentUrl()).contains("/admin/products/create");
    }

    @Test
    @Order(8)
    @DisplayName("TC_Y4_08 - Submit form trong hien thi loi validation")
    void test08_createValidationErrors() {
        ProductCreatePage create = createPage().openCreate();
        create.submit();
        create.waitForValidationErrors();

        assertThat(create.getErrorAlertText()).isNotBlank();
        assertThat(create.getFieldErrorCount()).isGreaterThanOrEqualTo(5);
    }

    @Test
    @Order(9)
    @Tag("smoke")
    @DisplayName("TC_Y4_09 - Tao san pham hop le thanh cong")
    void test09_createProductSuccess() {
        ProductCreatePage create = createPage().openCreate();
        create.fillForm(
                        CREATED_PRODUCT_NAME,
                        CREATED_PRODUCT_CATEGORY,
                        CREATED_PRODUCT_BRAND,
                        1_290_000L,
                        1_590_000L,
                        "Loa Bluetooth di dong chong nuoc cho bai kiem thu Y4.",
                        "San pham duoc tao tu dong boi bai kiem thu Selenium Y4 de kiem chung chuc nang Create.")
                .fillSpecs("Bluetooth 5.3\nChong nuoc IP67\nPin 12 gio")
                .fillImageUrl("")
                .setInStock(true)
                .setFeatured(true);

        create.submitAndWaitForSuccess();

        AdminProductListPage admin = adminListPage();
        String successMessage = admin.waitForSuccessMessage();
        assertThat(successMessage).contains("thành công");
        assertThat(admin.isProductPresent(CREATED_PRODUCT_NAME)).isTrue();
    }

    @Test
    @Order(10)
    @DisplayName("TC_Y4_10 - San pham moi xuat hien trong danh sach va tim kiem admin")
    void test10_createdProductVisibleInAdminList() {
        AdminProductListPage admin = adminListPage().openList();
        assertThat(admin.isProductPresent(CREATED_PRODUCT_NAME)).isTrue();

        admin.search(CREATED_PRODUCT_NAME);
        assertThat(admin.getRowCount()).isEqualTo(1);
        assertThat(admin.isProductPresent(CREATED_PRODUCT_NAME)).isTrue();
    }

    @Test
    @Order(11)
    @DisplayName("TC_Y4_11 - Mo trang chi tiet san pham vua tao")
    void test11_openCreatedProductDetail() {
        HomeProductListPage home = homePage().openHome().search(CREATED_PRODUCT_NAME);

        assertThat(home.getProductCount()).isEqualTo(1);
        home.openProductDetail(CREATED_PRODUCT_NAME);

        assertThat(driver.getCurrentUrl()).contains("/products/");
        assertThat(driver.getPageSource()).contains(CREATED_PRODUCT_NAME);
        assertThat(driver.getPageSource()).contains(CREATED_PRODUCT_BRAND);
    }
}
