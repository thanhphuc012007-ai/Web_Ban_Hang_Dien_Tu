# Y2 - TEST PLAN

**Môn học:** Kiểm thử nâng cao cùng AI (Java)  
**Dự án:** Electronic Store - Website bán hàng điện tử (Spring Boot 3.4.5 MVC + Thymeleaf + JSON)  
**Phạm vi:** Đăng ký, đăng nhập, đăng xuất, lưu trữ JSON, danh sách/tìm kiếm/lọc sản phẩm và thêm mới sản phẩm  
**Ngày lập:** 08/12/2026  
**Phiên bản:** 1.0 (áp dụng cho bộ test tự động JUnit 5 + Selenium)

---

## 1. Mục tiêu kiểm thử

1. Xác minh các chức năng Y1 (đăng ký, đăng nhập, đăng xuất, lưu tài khoản JSON) hoạt động đúng nghiệp vụ.
2. Xác minh các chức năng Y4 (Read/Search/Filter và Create sản phẩm) đúng đặc tả, đúng validation.
3. Kiểm tra các giá trị biên, dữ liệu sai, dữ liệu trùng và các luồng chuyển trạng thái phiên đăng nhập.
4. Tạo cơ sở truy vết từ Test Plan -> Test Case -> Test Script tự động -> Báo cáo kết quả.
5. Ghi nhận đầy đủ việc sử dụng AI + RAG trong thiết kế test case và viết test script.

## 2. Phạm vi và đối tượng kiểm thử

| Nhóm chức năng | Đối tượng | Mức kiểm thử |
|---|---|---|
| Đăng ký tài khoản | `AuthController`, `AuthService`, `RegisterForm`, `UserRepository` | Unit, Integration, E2E |
| Đăng nhập / Đăng xuất | `AuthController`, `AuthService`, `LoginForm`, `HttpSession` | Unit, Integration, E2E |
| Lưu trữ JSON | `UserRepository`, `data/users.json` | Repository |
| Xem danh sách sản phẩm | `HomeController`, `ProductService` | E2E, Integration |
| Tìm kiếm / lọc sản phẩm | `HomeController`, `ProductService`, `AdminProductController` | E2E, Integration |
| Thêm mới sản phẩm | `AdminProductController`, `ProductForm`, `ProductService` | Integration, E2E |

**Ngoài phạm vi:** thanh toán, giỏ hàng, phân quyền Admin, cơ sở dữ liệu SQL (dự án chủ động không dùng SQL).

## 3. Cơ sở kiến thức (RAG) - Business Rules

Các quy tắc dưới đây được trích từ mã nguồn và tài liệu dự án, dùng làm ngữ cảnh (RAG) đưa vào AI khi sinh Test Plan/Test Case.

| Mã | Quy tắc nghiệp vụ | Nguồn |
|---|---|---|
| BR-01 | Họ và tên, email, username, mật khẩu, xác nhận mật khẩu không được để trống | `RegisterForm`, `AuthService#register` |
| BR-02 | Email phải đúng định dạng `ten@domain.com` | `AuthService.EMAIL_PATTERN` |
| BR-03 | Email không được trùng, so sánh không phân biệt hoa/thường | `AuthService#validateRegistration`, `UserRepository#existsByEmailIgnoreCase` |
| BR-04 | Username không được chứa khoảng trắng | `AuthService#validateRegistration` |
| BR-05 | Username không được trùng, so sánh không phân biệt hoa/thường | `AuthService#validateRegistration` |
| BR-06 | Mật khẩu tối thiểu 8 ký tự | `AuthService.MIN_PASSWORD_LENGTH` |
| BR-07 | Xác nhận mật khẩu phải trùng khớp mật khẩu | `AuthService#validateRegistration` |
| BR-08 | Mật khẩu phải được mã hóa BCrypt trước khi lưu JSON | `AuthService#register` |
| BR-09 | Đăng nhập bằng username hoặc email, không phân biệt hoa/thường, tự trim khoảng trắng | `AuthService#authenticate` |
| BR-10 | Đăng nhập thành công tạo `HttpSession` mới; đăng xuất hủy session | `AuthController#processLogin`, `#performLogout` |
| BR-11 | Tài khoản đã lưu phải đọc lại được sau khi khởi động ứng dụng | `UserRepository#init`, `#save` |
| BR-12 | Danh sách sản phẩm mẫu có 12 sản phẩm, 7 danh mục | `ProductService` |
| BR-13 | Tìm kiếm theo tên, thương hiệu, danh mục, mô tả ngắn; không phân biệt hoa/thường | `ProductService#searchProducts` |
| BR-14 | Có thể kết hợp lọc danh mục và từ khóa | `ProductService#searchProducts` |
| BR-15 | Tên sản phẩm bắt buộc, tối đa 150 ký tự | `ProductForm` |
| BR-16 | Danh mục, thương hiệu, mô tả ngắn, mô tả chi tiết bắt buộc | `ProductForm` |
| BR-17 | Giá bán bắt buộc và tối thiểu 1 | `ProductForm` `@Min(1)` |
| BR-18 | Giá gốc bắt buộc và không âm | `ProductForm` `@Min(0)` |
| BR-19 | Mô tả ngắn tối đa 255 ký tự | `ProductForm` `@Size(max = 255)` |
| BR-20 | Ảnh trống thì dùng ảnh mặc định; thông số kỹ thuật tách theo từng dòng | `ProductService#create`, `AdminProductController#parseSpecs` |

## 4. Chiến lược kiểm thử

| Mức | Mục tiêu | Công cụ | Test class |
|---|---|---|---|
| Unit Test | Kiểm tra logic `AuthService` độc lập, mock repository | JUnit 5, Mockito, AssertJ | `AuthServiceTest` |
| Repository Test | Kiểm tra đọc/ghi JSON, tạo file, tự tăng ID, tìm kiếm | JUnit 5 `@TempDir`, Jackson | `UserRepositoryTest` |
| Integration Test | Kiểm tra Controller + Validation + Service + Repository + View + Session | Spring Boot Test, MockMvc | `AuthControllerIntegrationTest`, `AdminProductControllerIntegrationTest` |
| E2E UI Test | Kiểm tra giao diện thật trên Chrome, chụp ảnh minh chứng | Selenium WebDriver 4.54.0, Page Object Model, `WebDriverWait` | `AuthSeleniumE2ETest`, `ProductSeleniumE2ETest` |

**Nguyên tắc:** không dùng `Thread.sleep`; mọi thao tác UI chờ điều kiện cụ thể; mỗi bước quan trọng chụp ảnh; locator ưu tiên `id`/`data-testid` ổn định.

## 5. Kỹ thuật thiết kế test case

### 5.1. Phân vùng tương đương (Equivalence Partitioning)

| Trường | Phân vùng hợp lệ | Phân vùng không hợp lệ |
|---|---|---|
| Email | `an.nguyen@example.com` | thiếu `@`, thiếu domain, có khoảng trắng, chuỗi rỗng |
| Username | `nguyenvanan` | chứa khoảng trắng, rỗng, trùng username đã có |
| Mật khẩu | độ dài >= 8 | độ dài < 8, rỗng |
| Giá bán | số nguyên >= 1 | 0, số âm, bỏ trống |
| Giá gốc | số nguyên >= 0 | số âm, bỏ trống |
| Từ khóa tìm kiếm | chuỗi có kết quả | chuỗi không tồn tại |
| Danh mục | 1 trong 7 danh mục | danh mục không tồn tại (trả danh sách rỗng) |

### 5.2. Phân tích giá trị biên (Boundary Value Analysis)

| Trường | Dưới biên | Tại biên | Trên biên |
|---|---|---|---|
| Mật khẩu | 7 ký tự (lỗi) | 8 ký tự (hợp lệ) | 9 ký tự (hợp lệ) |
| Giá bán | 0 (lỗi) | 1 (hợp lệ) | 2 (hợp lệ) |
| Giá gốc | -1 (lỗi) | 0 (hợp lệ) | 1 (hợp lệ) |
| Tên sản phẩm | 150 ký tự (hợp lệ) | 151 ký tự (lỗi) | - |
| Mô tả ngắn | 255 ký tự (hợp lệ) | 256 ký tự (lỗi) | - |

### 5.3. Bảng quyết định đăng ký (Decision Table)

| Điều kiện | R1 | R2 | R3 | R4 | R5 | R6 | R7 |
|---|---|---|---|---|---|---|---|
| Đủ trường bắt buộc | N | Y | Y | Y | Y | Y | Y |
| Email đúng định dạng | - | N | Y | Y | Y | Y | Y |
| Email chưa tồn tại | - | - | N | Y | Y | Y | Y |
| Username không có khoảng trắng | - | - | - | N | Y | Y | Y |
| Username chưa tồn tại | - | - | - | - | N | Y | Y |
| Mật khẩu >= 8 | - | - | - | - | - | N | Y |
| Xác nhận mật khẩu khớp | - | - | - | - | - | - | Y |
| **Kết quả** | Lỗi tổng quát | Lỗi email | Lỗi trùng email | Lỗi username | Lỗi trùng username | Lỗi mật khẩu | Đăng ký thành công |

### 5.4. Chuyển trạng thái phiên đăng nhập (State Transition)

`Khách` -> (đăng ký hợp lệ) -> `Đã có tài khoản` -> (đăng nhập đúng) -> `Đã đăng nhập` -> (đăng xuất) -> `Khách`.

Các chuyển trạng thái sai: đăng nhập sai mật khẩu, tài khoản chưa tồn tại, truy cập `/login` hoặc `/register` khi đã đăng nhập.

### 5.5. Kết hợp tham số (Pairwise) cho tìm kiếm/lọc

Các cặp cần kiểm tra: `keyword` có/không + `category` có/không; keyword đúng/sai; category đúng/sai; keyword hoa/thường. Các tổ hợp chính được tự động hóa trong `HomeProductListPage` và `AdminProductControllerIntegrationTest`.

## 6. Kế hoạch thực thi

| STT | Hạng mục | Số test case thiết kế | Test class tự động | Ưu tiên |
|---|---|---|---|---|
| 1 | Đăng ký tài khoản | 29 | `AuthServiceTest`, `AuthControllerIntegrationTest`, `AuthSeleniumE2ETest` | Cao |
| 2 | Đăng nhập / Đăng xuất | 18 | `AuthServiceTest`, `AuthControllerIntegrationTest`, `AuthSeleniumE2ETest` | Cao |
| 3 | Lưu trữ JSON | 4 | `UserRepositoryTest` | Cao |
| 4 | Danh sách / tìm kiếm / lọc sản phẩm | 10 | `ProductSeleniumE2ETest`, `AdminProductControllerIntegrationTest` | Cao |
| 5 | Thêm mới sản phẩm (Create) | 12 | `AdminProductControllerIntegrationTest`, `ProductSeleniumE2ETest` | Cao |
|  | **Tổng** | **73 test case thiết kế** | **6 test class** |  |

Ghi chú: một test case thiết kế có thể được kiểm chứng ở nhiều tầng; số lượt thực thi tự động thực tế là 81 (bao gồm các lần chạy của `@ParameterizedTest`).

## 7. Điều kiện vào / ra

**Entry criteria**
- Mã nguồn build thành công (`mvn -DskipTests test-compile`).
- Môi trường có JDK 21, Chrome và ChromeDriver/Selenium Manager.
- Dữ liệu test độc lập: `data/users.json` của ứng dụng không bị thay đổi bởi test (dùng `@TempDir`).

**Exit criteria**
- 100% test case automated PASS.
- Không còn lỗi Severity 1/2 chưa xử lý.
- Báo cáo Extent HTML + ảnh chụp Selenium được sinh và lưu trong CI Artifacts.

## 8. Môi trường và lệnh chạy

```powershell
# Toàn bộ suite
mvn test

# Chỉ nhóm smoke (các luồng quan trọng)
mvn test -Dgroups=smoke

# Toàn bộ suite, xuất báo cáo Extent tại target/extent-reports/index.html
mvn test

# Chỉ bộ Y4 Selenium
mvn -Dtest=ProductSeleniumE2ETest test
```

## 9. Rủi ro và biện pháp

| Rủi ro | Ảnh hưởng | Biện pháp |
|---|---|---|
| ChromeDriver không tương thích Chrome | E2E fail | Dùng Selenium Manager; CI cài Chrome + ChromeDriver tương thích |
| Test E2E chạy song song gây tranh chấp dữ liệu | Kết quả không ổn định | Dữ liệu `@TempDir`, phương thức `synchronized` trong service, chạy tuần tự |
| Đọc DOM cũ sau tìm kiếm/lọc | Assertion sai | Chờ `stalenessOf(marker)` trước khi đọc kết quả mới |
| Thay đổi thông báo tiếng Việt | Assertion text fail | Tập trung thông báo trong `messages_vi.properties` |

## 10. Sử dụng AI + RAG

- AI được cung cấp ngữ cảnh nghiệp vụ (mục 3), mã nguồn `AuthService`, `ProductForm`, `AdminProductController` và thông báo lỗi tiếng Việt.
- Prompt và phiên bản AI sinh ra được ghi tại `docs/AI_EVIDENCE.md` (mục "Giai đoạn 1 - Thiết kế Test Case & Test Plan").
- Bản cuối cùng của Test Plan/Test Case do sinh viên chỉnh sửa: bổ sung giá trị biên theo code, ánh xạ đúng tên test method, loại bỏ test case không khả thi và cập nhật kết quả thực thi thực tế.

## 11. Tài liệu liên quan

- `docs/Y2_TEST_CASES.md` - bộ Test Case chi tiết và ma trận truy vết.
- `docs/AI_EVIDENCE.md` - minh chứng sử dụng AI cho Y2, Y3, Y4, Y5, Y6.
- `docs/Y5_CICD.md` - giải thích GitHub Actions workflow.
- `README.md` - tổng quan dự án và cách chạy.
