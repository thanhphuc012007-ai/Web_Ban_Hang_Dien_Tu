# BÁO CÁO Y4 — SELENIUM CRUD (CREATE & READ/SEARCH/FILTER)

**Thành viên 4:** PS48501 — Nguyễn Tấn Lộc  
**Dự án:** Electronic Store — Website Bán Hàng Điện Tử (Spring Boot 3.4.5 MVC, Thymeleaf)  
**Phạm vi:** Selenium CRUD — Create (thêm mới) & Read/Search/Filter (danh sách, tìm kiếm/lọc)  
**Công nghệ test:** Java 21, JUnit 5, Selenium WebDriver 4.54.0 (Chrome headless), Page Object Model, `WebDriverWait`  
**Ngày thực hiện:** 03/12/2026  
**Kết quả:** 11/11 test case Y4 PASS; toàn bộ suite 81/81 PASS (cập nhật 08/12/2026).

---

## 1. Mục tiêu và phạm vi

Phần Y4 của Thành viên 4 tập trung vào hai nhóm chức năng của màn hình CRUD sản phẩm:

1. **Create** — Admin thêm mới sản phẩm qua form có validation.
2. **Read / Search / Filter** — Hiển thị danh sách sản phẩm, tìm kiếm theo từ khóa và lọc theo danh mục.

Yêu cầu kỹ thuật đã thực hiện:

- Viết **Page Object** cho từng màn hình, không viết locator trực tiếp trong test.
- Sử dụng **`WebDriverWait` + `ExpectedConditions`** thay cho `Thread.sleep`.
- **Chụp ảnh minh chứng** sau mỗi bước kiểm thử đã pass assertion.
- Locator dùng `id` / `data-testid` ổn định để Thành viên 5 tái sử dụng cho Update/Delete.

---

## 2. Chức năng Create bổ sung vào hệ thống

Trước khi thực hiện Y4, dự án chỉ có màn hình Read/Search/Filter ở trang chủ, chưa có màn hình Admin thêm sản phẩm. Vì vậy Thành viên 4 đã bổ sung:

| Thành phần | Đường dẫn / File | Mô tả |
|---|---|---|
| Danh sách quản trị | `GET /admin/products` | Hiển thị danh sách, tìm kiếm theo `keyword`, lọc theo `category` |
| Form thêm mới | `GET /admin/products/create` | Form binding + hiển thị lỗi validation |
| Xử lý thêm mới | `POST /admin/products/create` | Validate, tạo sản phẩm, redirect kèm thông báo thành công |
| Controller | `controller/AdminProductController.java` | Điều phối request/response |
| Form model | `model/ProductForm.java` | Bean Validation cho các trường bắt buộc |
| Service | `service/ProductService.java` | Bổ sung `create(Product)` tự sinh ID, dữ liệu in-memory |
| Giao diện | `templates/admin/product-list.html`, `templates/admin/product-form.html` | Danh sách và form thêm mới |
| Đa ngôn ngữ | `messages_vi.properties`, `messages_en.properties` | Nhãn, thông báo lỗi và thông báo thành công |
| Điều hướng | `fragments/layout.html` | Link “Quản lý sản phẩm” trên navbar |

Các trường được kiểm tra phía server: tên sản phẩm, danh mục, thương hiệu, giá bán, giá gốc, mô tả ngắn, mô tả chi tiết. Ảnh và thông số kỹ thuật là tùy chọn; ảnh trống sẽ dùng ảnh mặc định.

---

## 3. Kiến trúc Page Object

| Lớp | Vai trò |
|---|---|
| `e2e/support/WebDriverFactory.java` | Khởi tạo Chrome headless, cấu hình chromedriver cache, tạo `WebDriverWait` (10 giây) |
| `e2e/support/ScreenshotUtils.java` | Chụp ảnh vào `test-screenshots/`, kiểm tra file tồn tại và có dữ liệu |
| `e2e/pages/BasePage.java` | Đóng gói `open/type/click/text/visible`, wait URL và các helper dùng chung |
| `e2e/pages/HomeProductListPage.java` | Trang chủ: danh sách, tìm kiếm, lọc danh mục, mở chi tiết |
| `e2e/pages/AdminProductListPage.java` | Màn hình quản trị: danh sách, tìm kiếm, lọc, mở form Create |
| `e2e/pages/ProductCreatePage.java` | Form Create: điền dữ liệu, submit, chờ validation/thành công |

Test sử dụng `@SpringBootTest(webEnvironment = RANDOM_PORT)` để chạy server thật trên cổng ngẫu nhiên, sau đó điều khiển Chrome thật.

---

## 4. Danh sách test case và kết quả

| Mã TC | Nội dung kiểm thử | Kết quả mong đợi | Trạng thái |
|---|---|---|---|
| TC_Y4_01 | Đọc danh sách sản phẩm trên trang chủ | Hiển thị tối thiểu 12 sản phẩm, có tên và số lượng | PASS |
| TC_Y4_02 | Tìm kiếm “MacBook” | Trả về đúng 1 sản phẩm chứa “MacBook” | PASS |
| TC_Y4_03 | Tìm kiếm chuỗi không tồn tại | Danh sách rỗng, hiển thị empty state | PASS |
| TC_Y4_04 | Tìm kiếm “macbook” (chữ thường) | Không phân biệt hoa/thường, trả về 1 kết quả | PASS |
| TC_Y4_05 | Lọc danh mục “Laptop” | Chỉ hiển thị sản phẩm thuộc Laptop (2 sản phẩm) | PASS |
| TC_Y4_06 | Kết hợp lọc “Tai nghe” + từ khóa “Sony” | Trả về đúng 1 sản phẩm | PASS |
| TC_Y4_07 | Mở form Create sản phẩm | Form hiển thị, URL `/admin/products/create` | PASS |
| TC_Y4_08 | Submit form trống | Hiển thị lỗi tổng quát và tối thiểu 5 lỗi trường | PASS |
| TC_Y4_09 | Tạo sản phẩm hợp lệ | Redirect về danh sách, thông báo thành công, sản phẩm xuất hiện | PASS |
| TC_Y4_10 | Sản phẩm mới trong danh sách/tìm kiếm admin | Tìm đúng 1 dòng là sản phẩm vừa tạo | PASS |
| TC_Y4_11 | Mở chi tiết sản phẩm vừa tạo | Trang chi tiết hiển thị đúng tên và thương hiệu | PASS |

**Tổng hợp:** 11/11 PASS — Failures: 0, Errors: 0, Skipped: 0.

---

## 5. Cơ chế wait và chụp ảnh minh chứng

### 5.1. Wait tường minh

Không dùng `Thread.sleep`. Mỗi thao tác chờ điều kiện cụ thể:

```java
protected WebElement visible(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
}

protected void waitForUrlContains(String fragment) {
    wait.until(ExpectedConditions.urlContains(fragment));
}
```

Sau khi tìm kiếm/lọc, test còn chờ phần tử cũ **stale** rồi mới chờ kết quả mới, tránh đọc nhầm DOM cũ:

```java
private void waitForRefresh(WebElement marker) {
    if (marker != null) {
        wait.until(ExpectedConditions.stalenessOf(marker));
    }
}
```

### 5.2. Chụp ảnh

```java
public static Path capture(WebDriver driver, Path dir, String fileName) throws IOException {
    Files.createDirectories(dir);
    File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
    Path destination = dir.resolve(fileName);
    Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
    if (!Files.exists(destination) || Files.size(destination) <= 0L) {
        throw new IllegalStateException("Screenshot is empty: " + destination);
    }
    return destination;
}
```

Ảnh được lưu tại `test-screenshots/` với tiền tố `y4_`.

---

## 6. Hướng dẫn chạy kiểm thử

```powershell
# Tại thư mục dự án
mvn test

# Chỉ chạy bộ test Y4
mvn -Dtest=ProductSeleniumE2ETest test

# Chạy ở chế độ có giao diện (mặc định là headless)
mvn -Dtest=ProductSeleniumE2ETest -Dselenium.headless=false test
```

Yêu cầu môi trường: JDK 21, Chrome, chromedriver (Selenium Manager hoặc cache `~/.cache/selenium/chromedriver`).

---

## 7. Kết quả tổng hợp toàn bộ suite

| Bộ test | Số test | Kết quả |
|---|---|---|
| `AuthServiceTest` | 30 | PASS |
| `UserRepositoryTest` | 4 | PASS |
| `AuthControllerIntegrationTest` | 18 | PASS |
| `AdminProductControllerIntegrationTest` (bổ sung Y2/Y3) | 11 | PASS |
| `AuthSeleniumE2ETest` | 7 | PASS |
| `ProductSeleniumE2ETest` (Y4) | 11 | PASS |
| **Tổng** | **81** | **81/81 PASS** |

Thời gian chạy toàn bộ suite: khoảng 38 giây (BUILD SUCCESS), báo cáo Extent tại `target/extent-reports/index.html`.

---

## 8. Minh chứng hình ảnh

| Hình | Mô tả | Tệp |
|---|---|---|
| 1 | Danh sách sản phẩm trên trang chủ | `test-screenshots/y4_01_product_list.png` |
| 2 | Tìm kiếm “MacBook” có kết quả | `test-screenshots/y4_02_search_found.png` |
| 3 | Tìm kiếm không có kết quả | `test-screenshots/y4_03_search_empty.png` |
| 4 | Tìm kiếm không phân biệt hoa/thường | `test-screenshots/y4_04_search_case_insensitive.png` |
| 5 | Lọc danh mục Laptop | `test-screenshots/y4_05_filter_category.png` |
| 6 | Kết hợp lọc Tai nghe + từ khóa Sony | `test-screenshots/y4_06_filter_and_search.png` |
| 7 | Form thêm sản phẩm | `test-screenshots/y4_07_create_form.png` |
| 8 | Lỗi validation khi submit trống | `test-screenshots/y4_08_create_validation.png` |
| 9 | Tạo sản phẩm thành công | `test-screenshots/y4_09_create_success.png` |
| 10 | Sản phẩm mới trong danh sách admin | `test-screenshots/y4_10_created_product_in_admin_list.png` |
| 11 | Chi tiết sản phẩm vừa tạo | `test-screenshots/y4_11_created_product_detail.png` |

---

## 9. Hạn chế và hướng phát triển

- Dữ liệu sản phẩm đang lưu **in-memory** (theo thiết kế hiện tại của dự án), sẽ trở về dữ liệu mẫu khi khởi động lại. Nếu nhóm cần lưu bền vững, có thể bổ sung repository JSON tương tự `UserRepository`.
- Màn hình quản trị hiện **chưa phân quyền Admin** do dự án chưa có role/interceptor. Có thể bọc `AuthInterceptor` ở giai đoạn hoàn thiện.
- Phần **Update/Delete** thuộc phạm vi Thành viên 5; các locator `id`/`data-testid` trong Page Object và bảng admin đã được chuẩn bị để tái sử dụng, đảm bảo thống nhất POM giữa hai luồng Y4.
