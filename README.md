# Electronic Store — Website Bán Hàng Điện Tử (Assignment Y1 - Y6, Không Sử Dụng SQL)

Ứng dụng web bán hàng điện tử trực tuyến được xây dựng theo kiến trúc **Spring Boot MVC + Thymeleaf + JSON**, hoàn thiện đầy đủ Assignment môn *Kiểm thử nâng cao cùng AI (Java)*: Y1 (ứng dụng), Y2 (Test Plan/Test Case), Y3 (JUnit), Y4 (Selenium CRUD), Y5 (GitHub Actions), Y6 (minh chứng AI).

> **Lưu ý quan trọng:** Dự án **KHÔNG sử dụng SQL** (không MySQL, không SQL Server, không PostgreSQL, không JDBC, không JPA/Hibernate). Toàn bộ dữ liệu tài khoản được lưu trữ trong file JSON `data/users.json` thông qua Jackson `ObjectMapper`, mật khẩu được mã hóa bằng **BCrypt**, và danh sách sản phẩm mẫu được khai báo trong Java.

---

## 1. Công nghệ sử dụng

- **Java JDK 21**
- **Spring Boot 3.4.5** (Spring Web MVC, Embedded Tomcat, Bean Validation)
- **Thymeleaf** (Layout fragments, `th:object`, `th:field`, `th:errors`, i18n Việt/Anh)
- **Maven**
- **HTML5 / CSS3 / JavaScript**
- **BCrypt (`BCryptPasswordEncoder`)** từ `spring-security-crypto`
- **HttpSession** quản lý phiên đăng nhập
- **Jackson `ObjectMapper`** đọc/ghi dữ liệu tài khoản JSON

---

## 2. Cấu trúc thư mục dự án

```text
Web_Bán_Hàng_Điện_Tử/
│
├── .github/workflows/
│   └── ci.yml                         # Y5 - GitHub Actions (full/smoke, artifacts)
│
├── docs/
│   ├── Y2_TEST_PLAN.md                # Y2 - Test Plan + business rule RAG
│   ├── Y2_TEST_CASES.md               # Y2 - 73 test case chi tiết + truy vết
│   ├── Y5_CICD.md                     # Y5 - Giải thích workflow
│   └── AI_EVIDENCE.md                 # Y6 - Prompt + minh chứng sử dụng AI
│
├── src/main/java/com/electronicstore/
│   ├── ElectronicStoreApplication.java
│   ├── config/
│   │   └── AppConfig.java
│   ├── controller/
│   │   ├── HomeController.java
│   │   ├── AuthController.java
│   │   ├── ProductController.java
│   │   └── AdminProductController.java
│   ├── model/
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── RegisterForm.java
│   │   ├── LoginForm.java
│   │   ├── ProductForm.java
│   │   └── UserSession.java
│   ├── service/
│   │   ├── AuthService.java
│   │   └── ProductService.java
│   └── repository/
│       └── UserRepository.java
│
├── src/main/resources/
│   ├── templates/
│   │   ├── fragments/
│   │   │   └── layout.html
│   │   ├── admin/
│   │   │   ├── product-list.html
│   │   │   └── product-form.html
│   │   ├── index.html
│   │   ├── login.html
│   │   ├── register.html
│   │   └── product-detail.html
│   ├── static/
│   │   ├── css/
│   │   │   └── style.css
│   │   ├── js/
│   │   │   └── script.js
│   │   └── images/products/
│   │       └── *.svg
│   ├── application.properties
│   ├── messages.properties
│   ├── messages_vi.properties
│   └── messages_en.properties
│
├── src/test/java/com/electronicstore/
│   ├── controller/
│   │   ├── AuthControllerIntegrationTest.java
│   │   └── AdminProductControllerIntegrationTest.java
│   ├── repository/
│   │   └── UserRepositoryTest.java
│   ├── service/
│   │   └── AuthServiceTest.java
│   ├── support/
│   │   └── ExtentReportExtension.java
│   └── e2e/
│       ├── AuthSeleniumE2ETest.java
│       ├── ProductSeleniumE2ETest.java
│       ├── pages/                     # Page Object Model
│       └── support/                   # WebDriverFactory, ScreenshotUtils
│
├── data/
│   └── users.json
│
├── pom.xml
└── README.md
```

---

## 3. Các chức năng đã hoàn thiện (Phạm vi Y1)

1. **Trang chủ (`/`):**
   - Logo **Electronic Store**, thanh điều hướng, thanh tìm kiếm từ khóa, chuyển đổi ngôn ngữ VI/EN.
   - Banner giới thiệu cửa hàng.
   - Bộ lọc 7 danh mục sản phẩm: **Laptop, Điện thoại, Tai nghe, Bàn phím, Chuột máy tính, Màn hình, Phụ kiện công nghệ**.
   - Danh sách sản phẩm với hình ảnh, tên, thương hiệu, tình trạng, giá bán, nút **Xem chi tiết**.
   - Hiển thị nút **Đăng nhập / Đăng ký** khi chưa đăng nhập, hoặc lời chào + nút **Đăng xuất** khi đã đăng nhập.
2. **Chi tiết sản phẩm (`/products/{id}`):**
   - Hiển thị hình ảnh, tên sản phẩm, giá bán, danh mục, thương hiệu, tình trạng, mô tả chi tiết, thông số kỹ thuật, sản phẩm cùng danh mục và nút **Quay lại trang chủ**.
3. **Đăng ký (`/register`):**
   - Các trường: Họ và tên, Email, Tên đăng nhập, Mật khẩu, Xác nhận mật khẩu.
   - Kiểm tra dữ liệu chặt chẽ phía backend (`@Valid` + `BindingResult` + `AuthService`):
     - Không để trống thông tin.
     - Email đúng định dạng và không trùng lặp.
     - Username không chứa khoảng trắng và không trùng lặp.
     - Mật khẩu tối thiểu 8 ký tự.
     - Mật khẩu xác nhận trùng khớp.
   - Mã hóa mật khẩu bằng **BCrypt** và lưu vào `data/users.json` (tự động tạo thư mục/file nếu thiếu, xử lý an toàn khi file rỗng, không làm mất tài khoản cũ).
   - Chuyển hướng sang `/login` kèm thông báo thành công.
4. **Đăng nhập (`/login`):**
   - Cho phép đăng nhập bằng **Tên đăng nhập hoặc Email**.
   - Đối chiếu dữ liệu từ `data/users.json` và xác thực mật khẩu qua `BCryptPasswordEncoder.matches()`.
   - Tạo `HttpSession` khi hợp lệ và chuyển hướng về trang chủ; hiển thị thông báo lỗi khi sai hoặc tài khoản chưa đăng ký.
5. **Đăng xuất (`/logout`):**
   - Hủy `HttpSession`, chuyển về trang chủ và hiển thị lại nút **Đăng nhập**, **Đăng ký**.

---

## 4. Hướng dẫn chạy dự án

Không yêu cầu cài đặt MySQL, SQL Server hay tạo database.

1. **Cài đặt Java JDK 21** (đảm bảo `JAVA_HOME` trỏ tới JDK 21).
2. **Mở IntelliJ IDEA hoặc Eclipse** (hoặc VS Code có Extension Pack for Java).
3. **Mở dự án Maven**: Chọn `Open` / `Import Existing Maven Project` và chọn file `pom.xml`.
4. **Tải các thư viện cần thiết**: Chờ IDE sync Maven (`Reload All Maven Projects`).
5. **Chạy ứng dụng**: Mở file `src/main/java/com/electronicstore/ElectronicStoreApplication.java` và nhấn **Run** (hoặc chạy lệnh `mvn spring-boot:run`).
6. **Truy cập trình duyệt**: Mở địa chỉ [`http://localhost:8080`](http://localhost:8080).
7. **Thử đăng ký tài khoản**: Nhấn nút **Đăng ký**, điền đầy đủ thông tin và gửi form.
8. **Kiểm tra file `data/users.json`**: Mở `data/users.json` để xác nhận tài khoản mới đã được lưu với mật khẩu đã mã hóa BCrypt (`$2a$...`).
9. **Thử đăng nhập**: Đăng nhập bằng username hoặc email vừa tạo; quan sát thanh điều hướng hiển thị tên người dùng và nút **Đăng xuất**.
10. **Thử đăng xuất**: Nhấn **Đăng xuất** để hủy `HttpSession` và quay lại trạng thái khách.
11. **Khởi động lại ứng dụng**: Dừng server và chạy lại `ElectronicStoreApplication.java`, sau đó đăng nhập lại với tài khoản cũ để kiểm tra dữ liệu vẫn được đọc tự động từ `data/users.json`.

---

## 5. Bảng kiểm thử chức năng Y1

| STT | Trường hợp kiểm thử | Kết quả mong đợi |
|---|---|---|
| 1 | Đăng ký hợp lệ | Lưu user (BCrypt) vào `data/users.json`, chuyển `/login` báo thành công |
| 2 | Đăng ký email đã tồn tại | Báo lỗi trùng email, giữ lại thông tin form |
| 3 | Đăng ký username đã tồn tại | Báo lỗi trùng username, giữ lại thông tin form |
| 4 | Đăng ký thiếu thông tin | Báo lỗi trường bắt buộc phía backend |
| 5 | Email sai định dạng | Báo lỗi định dạng email hợp lệ |
| 6 | Mật khẩu dưới 8 ký tự | Báo lỗi độ dài tối thiểu 8 ký tự |
| 7 | Xác nhận mật khẩu sai | Báo lỗi mật khẩu xác nhận không trùng khớp |
| 8 | Đăng nhập đúng | Tạo `HttpSession`, chuyển trang chủ và hiển thị tên |
| 9 | Đăng nhập sai mật khẩu / chưa đăng ký | Báo lỗi đăng nhập thất bại |
| 10 | Đăng nhập bằng email | Đăng nhập thành công và tạo `HttpSession` |
| 11 | Đăng xuất | Hủy `HttpSession`, hiển thị lại nút Đăng nhập / Đăng ký |
| 12 | Khởi động lại ứng dụng | Tài khoản đã đăng ký trước đó vẫn đăng nhập bình thường |

---

## 6. Y4 — Selenium CRUD (Create & Read/Search/Filter)

Phần của Thành viên 4 bổ sung màn hình quản trị sản phẩm và bộ test Selenium dùng Page Object:

| Chức năng | Đường dẫn |
|---|---|
| Danh sách quản trị + tìm kiếm/lọc | `GET /admin/products` |
| Form thêm sản phẩm | `GET /admin/products/create` |
| Xử lý thêm sản phẩm | `POST /admin/products/create` |

Mã nguồn chính:

- `src/main/java/com/electronicstore/controller/AdminProductController.java`
- `src/main/java/com/electronicstore/model/ProductForm.java`
- `src/main/java/com/electronicstore/service/ProductService.java` (hàm `create`)
- `src/main/resources/templates/admin/product-list.html`
- `src/main/resources/templates/admin/product-form.html`

Bộ test Selenium (11 test case, tự chụp ảnh vào `test-screenshots/y4_*.png`):

- `src/test/java/com/electronicstore/e2e/ProductSeleniumE2ETest.java`
- Page Object: `src/test/java/com/electronicstore/e2e/pages/`
- Hỗ trợ: `src/test/java/com/electronicstore/e2e/support/`

Chạy riêng bộ test Y4:

```bash
mvn -Dtest=ProductSeleniumE2ETest test
```

Báo cáo chi tiết: `BaoCao_Y4_Selenium_CRUD_ThanhVien4.md` / `.docx`.

---

## 7. Y2 — Test Plan & Test Cases

- **Test Plan:** `docs/Y2_TEST_PLAN.md` — mục tiêu, phạm vi, 20 business rule (RAG), chiến lược 4 tầng, kỹ thuật phân vùng tương đương / giá trị biên / bảng quyết định / chuyển trạng thái, entry-exit criteria, rủi ro.
- **Bộ Test Case chi tiết:** `docs/Y2_TEST_CASES.md` — 73 test case, dữ liệu cụ thể, kết quả mong đợi, ánh xạ tới 81 lượt thực thi tự động và ma trận truy vết.
- **Prompt + RAG + chỉnh sửa AI:** `docs/AI_EVIDENCE.md` (giai đoạn 1).

Các kỹ thuật đã áp dụng:

| Kỹ thuật | Ví dụ |
|---|---|
| Phân vùng tương đương | Email hợp lệ / sai định dạng / trùng; giá bán hợp lệ / 0 / âm |
| Giá trị biên | Mật khẩu 7/8/9; giá 0/1; tên 150/151; mô tả ngắn 255/256 |
| Bảng quyết định | 7 tổ hợp điều kiện đăng ký từ thiếu dữ liệu đến thành công |
| Chuyển trạng thái | Khách -> đã đăng ký -> đã đăng nhập -> đăng xuất |
| Pairwise | Kết hợp `category` + `keyword` khi tìm kiếm/lọc |

---

## 8. Y3 — JUnit 5 & Kết quả thực thi

Toàn bộ test được viết bằng JUnit 5, Mockito, Spring Boot Test, MockMvc, AssertJ và Selenium:

| Test class | Loại | Số lượt | Kết quả |
|---|---|---|---|
| `AuthServiceTest` | Unit (Mockito) | 30 | PASS |
| `UserRepositoryTest` | Repository (`@TempDir`) | 4 | PASS |
| `AuthControllerIntegrationTest` | Integration (MockMvc) | 18 | PASS |
| `AdminProductControllerIntegrationTest` | Integration (MockMvc) | 11 | PASS |
| `AuthSeleniumE2ETest` | E2E (Chrome + screenshot) | 7 | PASS |
| `ProductSeleniumE2ETest` | E2E (Chrome + screenshot) | 11 | PASS |
| **Tổng** |  | **81** | **81/81 PASS** |

Báo cáo HTML tự động (ExtentReports): `target/extent-reports/index.html`  
Báo cáo Surefire: `target/surefire-reports/`  
Ảnh minh chứng: `test-screenshots/`

---

## 9. Y5 — GitHub Actions CI/CD

Workflow: `.github/workflows/ci.yml`

- Tự động chạy khi `push` và `pull_request`.
- Hỗ trợ chạy nhóm **smoke** qua `workflow_dispatch` hoặc lệnh `mvn test -Dgroups=smoke`.
- Cài JDK 21, Chrome + ChromeDriver, chạy Maven test.
- Upload **Extent + Surefire report** và **ảnh Selenium** lên Artifacts (`if: always()`).
- Ghi tóm tắt `Tests run` vào GitHub Step Summary.

Chi tiết và hướng dẫn xử lý sự cố: `docs/Y5_CICD.md`.

---

## 10. Y6 — Minh chứng sử dụng AI

`docs/AI_EVIDENCE.md` ghi lại đầy đủ 5 giai đoạn theo yêu cầu:

| Giai đoạn | Minh chứng |
|---|---|
| Thiết kế Test Case & Test Plan | Prompt + RAG business rule, bản AI sinh, bản chỉnh sửa cuối |
| Viết Page Object & Test Script | Prompt, code AI nháp vs code cuối (thay `Thread.sleep`, locator, stale wait) |
| Xử lý lỗi & Debug | Stack trace `StaleElementReferenceException`, phân tích AI, cách sửa và xác nhận |
| Viết GitHub Actions | Prompt, YAML AI nháp vs YAML cuối, giải thích từng bước |
| Tối ưu & Review | 8 đề xuất của AI, quyết định áp dụng/không áp dụng và lý do |

---

## 11. Lệnh chạy kiểm thử nhanh

```powershell
# Toàn bộ suite + Extent report
mvn clean test

# Nhóm smoke (6 luồng E2E trọng yếu)
mvn test -Dgroups=smoke

# Chỉ unit + integration (bỏ E2E)
mvn test -DexcludedGroups=e2e

# Chỉ một test class
mvn -Dtest=AdminProductControllerIntegrationTest test
```
