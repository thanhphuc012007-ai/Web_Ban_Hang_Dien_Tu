# Y6 - MINH CHỨNG SỬ DỤNG AI

**Dự án:** Electronic Store - Kiểm thử nâng cao cùng AI (Java)  
**Công cụ AI sử dụng:** AI Agent trong IDE (opencode), model `deepseek-v4.1-flash-free`  
**Phiên làm việc:** 08/12/2026  
**Nguyên tắc ghi chép:** mỗi giai đoạn gồm (1) prompt đã dùng, (2) đầu ra AI, (3) chỉnh sửa/kiểm chứng của sinh viên, (4) file minh chứng.

> Ghi chú: AI đóng vai trò trợ lý thiết kế, sinh khung và rà soát. Mọi thay đổi cuối cùng đều được sinh viên đọc lại, chạy test và chỉnh sửa theo mã nguồn thực tế. Các thông báo tiếng Việt, tên test method và kết quả thực thi là phiên bản cuối do sinh viên xác nhận.

---

## Bảng tổng hợp minh chứng

| Giai đoạn | Yêu cầu AI | Prompt chính | Đầu ra AI | Phiên bản cuối | File |
|---|---|---|---|---|---|
| 1. Thiết kế Test Case & Test Plan | Gen AI + RAG | Cung cấp business rule + mã nguồn, yêu cầu Test Plan ngắn + test case chi tiết | Dàn ý Test Plan, bảng test case sơ bộ | Bổ sung 20 business rule, 73 test case, truy vết 81 lượt test | `docs/Y2_TEST_PLAN.md`, `docs/Y2_TEST_CASES.md` |
| 2. Viết Page Object & Test Script | AI Agent | Sinh Page Object cho Home/Admin/Create, dùng WebDriverWait, không `Thread.sleep` | Khung Page Object + locator XPath theo text | Thay locator bằng `id`/`data-testid`; thêm `stalenessOf`; bổ sung chụp ảnh | `src/test/java/com/electronicstore/e2e/pages/*` |
| 3. Xử lý lỗi & Debug | AI Agent | Phân tích `StaleElementReferenceException` khi tìm kiếm/lọc | Giải thích nguyên nhân, đề xuất `stalenessOf` + wait điều kiện | Áp dụng `waitForRefresh` trước khi đọc kết quả mới | `HomeProductListPage`, `AdminProductListPage` |
| 4. Viết GitHub Actions | Gen AI | Sinh workflow chạy test khi push/PR, hỗ trợ smoke, upload report | YAML v1 chỉ chạy `mvn test` | Thêm setup Chrome/ChromeDriver, input smoke, Extent/Surefire artifact, quyền, concurrency | `.github/workflows/ci.yml` |
| 5. Tối ưu & Review | AI Agent | Review code test, đề xuất cải tiến | Danh sách 8 đề xuất | Áp dụng 6, giữ nguyên 2 có lý do | Tài liệu này, mục 6 |

---

## Giai đoạn 1 - Thiết kế Test Case & Test Plan (Gen AI + RAG)

### 1.1. Prompt gửi AI

```text
Vai trò: Senior QA Engineer cho dự án Spring Boot MVC + Thymeleaf + JSON (không SQL).

Ngữ cảnh RAG (business rule trích từ mã nguồn):
- RegisterForm/AuthService: fullName, email, username, password, confirmPassword bắt buộc.
- Email đúng regex ^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$; email không trùng (ignore case).
- Username không chứa khoảng trắng, không trùng (ignore case).
- Mật khẩu tối thiểu 8 ký tự; xác nhận mật khẩu phải khớp; lưu BCrypt.
- Đăng nhập bằng username hoặc email, ignore case, trim; thành công tạo HttpSession.
- Đăng xuất hủy session.
- UserRepository lưu JSON, tự tạo file, tự tăng ID, không mất user cũ.
- ProductService có 12 sản phẩm, 7 danh mục; tìm kiếm theo tên/thương hiệu/danh mục/mô tả ngắn, ignore case; kết hợp được category + keyword.
- ProductForm: name bắt buộc max 150; category/brand/shortDescription/description bắt buộc; shortDescription max 255; price min 1; originalPrice min 0; ảnh trống dùng ảnh mặc định.
- Giao diện có thông báo tiếng Việt trong messages_vi.properties.

Yêu cầu:
1. Sinh Test Plan ngắn gọn (mục tiêu, phạm vi, chiến lược, môi trường, entry/exit criteria, rủi ro).
2. Sinh bộ test case chi tiết cho controller/service/repository theo các kỹ thuật: phân vùng tương đương, giá trị biên, bảng quyết định, chuyển trạng thái.
3. Với mỗi test case, nêu dữ liệu cụ thể và kết quả mong đợi.
4. Đề xuất cách ánh xạ sang JUnit 5, MockMvc và Selenium Page Object.
```

### 1.2. Đầu ra AI (bản nháp v1)

AI trả về:
- Dàn ý Test Plan gồm 8 mục.
- 3 nhóm test case: đăng ký (12 case), đăng nhập (8 case), sản phẩm (8 case).
- Gợi ý dùng `@ParameterizedTest` cho email sai, `MockMvc` cho controller và `@TempDir` cho JSON.
- Gợi ý dùng Selenium cho luồng đăng ký/đăng nhập và CRUD sản phẩm.

### 1.3. Chỉnh sửa của sinh viên (bản cuối v2)

| Điểm AI sinh | Chỉnh sửa cuối | Lý do |
|---|---|---|
| 12 test case đăng ký | 29 test case, tách theo 3 tầng unit/integration/E2E | Bao phủ cả validation service, controller và giao diện thật |
| Chưa có case biên sản phẩm | Thêm price=0, originalPrice=-1, name=151, shortDescription=256 | Đối chiếu `@Min`, `@Size` trong `ProductForm` |
| Ghi "dùng SQL" trong mẫu | Loại bỏ toàn bộ SQL/JPA | Dự án chủ động dùng JSON theo Y1 |
| Chưa có truy vết | Thêm ma trận test case -> test class -> số lượt chạy | Phục vụ Y3/Y6 và bảo vệ assignment |
| Chưa nêu dữ liệu test độc lập | Bổ sung `@TempDir`, cổng ngẫu nhiên, không ghi `data/users.json` thật | Tránh làm hỏng dữ liệu ứng dụng |

Kết quả cuối: **73 test case thiết kế**, ánh xạ **81 lượt thực thi tự động** tại `docs/Y2_TEST_CASES.md`.

---

## Giai đoạn 2 - Viết Page Object & Test Script

### 2.1. Prompt gửi AI

```text
Sinh Page Object Model cho Selenium 4.54.0 (Java 21) cho các màn hình:
1. Trang chủ: ô tìm kiếm, nút tìm kiếm, pill danh mục, danh sách product-card, empty state.
2. Trang admin: bảng product-row, ô keyword, select category, nút search, nút tạo, success alert.
3. Form tạo sản phẩm: các input theo id, checkbox inStock/featured, nút submit, vùng lỗi validation.

Ràng buộc:
- Dùng WebDriverWait + ExpectedConditions, KHÔNG dùng Thread.sleep.
- Có BasePage đóng gói open/type/click/text/visible/waitForUrlContains.
- Sau khi search/filter phải chờ DOM cũ stale trước khi đọc kết quả mới.
- Ưu tiên locator ổn định id/data-testid; chỉ dùng XPath khi bắt buộc.
- Trả về code đầy đủ và giải thích ngắn từng lớp.
```

### 2.2. Đầu ra AI (bản nháp v1)

AI sinh 4 lớp `BasePage`, `HomeProductListPage`, `AdminProductListPage`, `ProductCreatePage` với:
- Locator ban đầu dùng XPath theo text tiếng Việt.
- `Thread.sleep(1000)` sau khi search.
- Chưa có xử lý stale element.

### 2.3. So sánh AI vs code cuối

**AI draft (rút gọn):**

```java
public HomeProductListPage search(String keyword) {
    driver.findElement(By.name("keyword")).sendKeys(keyword);
    driver.findElement(By.cssSelector("button[type=submit]")).click();
    Thread.sleep(1000); // AI đề xuất chờ cứng
    return this;
}
```

**Code cuối (đã chỉnh sửa):**

```java
public HomeProductListPage search(String keyword) {
    WebElement marker = currentResultMarker();
    type(SEARCH_INPUT, keyword);          // locator CSS ổn định
    click(SEARCH_BUTTON);
    waitForUrlContains("keyword=");        // chờ URL phản ánh điều kiện
    waitForRefresh(marker);                // chờ DOM cũ stale
    waitForResultState();                  // chờ card hoặc empty state
    return this;
}
```

| Thay đổi | Trước (AI) | Sau (sinh viên) | Lý do |
|---|---|---|---|
| Chờ | `Thread.sleep(1000)` | `WebDriverWait` + `ExpectedConditions` | Không flaky, chạy nhanh hơn |
| Locator | XPath theo text | `id` / CSS class ổn định | Ít phụ thuộc thay đổi giao diện/ngôn ngữ |
| Kết quả cũ | Đọc ngay sau click | `stalenessOf(marker)` | Tránh đọc nhầm DOM cũ |
| Ảnh | Không có | `ScreenshotUtils.capture` + gắn vào Extent | Minh chứng trực quan |

Mã cuối: `src/test/java/com/electronicstore/e2e/pages/BasePage.java`, `HomeProductListPage.java`, `AdminProductListPage.java`, `ProductCreatePage.java`.

---

## Giai đoạn 3 - Xử lý lỗi & Debug

### 3.1. Log lỗi gửi AI

Trong quá trình phát triển, sau khi bấm tìm kiếm/lọc, test đọc danh sách quá sớm và gặp lỗi:

```text
org.openqa.selenium.StaleElementReferenceException: stale element reference:
element is not attached to the page document
  (Session info: chrome=...)
For documentation on this error, please visit:
https://www.selenium.dev/documentation/webdriver/troubleshooting/errors#staleelementreferenceexception
Build info: version: '4.54.0', revision: '...'
System info: os.name: 'Windows 11', os.arch: 'amd64'
Driver info: org.openqa.selenium.chrome.ChromeDriver
Command: [..., getElementText {id=...}]
Capabilities {browserName: chrome, ...}
```

### 3.2. Prompt phân tích

```text
Đây là stack trace StaleElementReferenceException khi chạy Selenium test tìm kiếm sản phẩm.
Ngữ cảnh: test lấy danh sách product-card, sau đó submit form search và đọc lại danh sách ngay.
Hãy:
1. Giải thích nguyên nhân.
2. Đề xuất cách sửa ổn định, không dùng Thread.sleep.
3. Cho ví dụ code Java với WebDriverWait.
```

### 3.3. AI phản hồi

- Nguyên nhân: sau khi submit, trang được render lại; các `WebElement` cũ bị detach khỏi DOM.
- Đề xuất: lưu một phần tử đại diện trước khi thao tác, sau đó chờ `ExpectedConditions.stalenessOf(marker)` rồi mới đọc danh sách mới.
- Bổ sung `waitForResultState()` chờ có `product-card` hoặc `empty-state` để tránh assert khi trang chưa render xong.

### 3.4. Áp dụng và xác nhận

```java
private void waitForRefresh(WebElement marker) {
    if (marker != null) {
        wait.until(ExpectedConditions.stalenessOf(marker));
    }
}
```

Đã áp dụng cho cả `HomeProductListPage` và `AdminProductListPage`. Sau khi sửa, chạy lại `mvn test`: **81/81 PASS**, không còn stale element.

---

## Giai đoạn 4 - Viết GitHub Actions

### 4.1. Prompt gửi AI

```text
Sinh GitHub Actions workflow cho dự án Maven Spring Boot + Selenium:
- Trigger khi push và pull_request.
- Hỗ trợ chạy nhóm test smoke thủ công.
- Cài JDK 21, Chrome và ChromeDriver.
- Chạy mvn test.
- Upload báo cáo HTML Extent (target/extent-reports) và Surefire + ảnh Selenium.
- Không commit secret; dùng actions chính thức.
Giải thích từng bước trong YAML.
```

### 4.2. Đầu ra AI (v1) và chỉnh sửa (v2)

**AI v1 (rút gọn):**

```yaml
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '21' }
      - run: mvn test
      - uses: actions/upload-artifact@v4
        with: { name: report, path: target/surefire-reports }
```

**Bản cuối:** `.github/workflows/ci.yml` có thêm:
- `workflow_dispatch.inputs.test_group` với 2 lựa chọn `full` / `smoke`.
- `browser-actions/setup-chrome@v2` + `install-chromedriver: true`; cấu hình `CHROME_BIN`, `SE_CHROME_BIN`, symlink `google-chrome`.
- Truyền `-Dwebdriver.chrome.driver="$CHROMEDRIVER_PATH"` cho Maven.
- Upload 2 artifact: báo cáo (`target/extent-reports`, `target/surefire-reports`) và ảnh (`test-screenshots`).
- `if: always()` để vẫn upload khi test fail; `permissions: contents: read`; `concurrency` chống chạy trùng.
- Ghi tóm tắt `Tests run` vào `$GITHUB_STEP_SUMMARY`.

### 4.3. Giải thích YAML

| Thành phần | Ý nghĩa |
|---|---|
| `on: push`, `pull_request` | Tự động chạy khi có thay đổi mã nguồn hoặc PR |
| `workflow_dispatch.inputs.test_group` | Cho phép chọn `smoke` khi chạy tay |
| `actions/setup-java@v4` + `cache: maven` | Cài JDK 21 và cache dependency Maven |
| `browser-actions/setup-chrome@v2` | Cài Chrome + ChromeDriver tương thích trên runner Linux |
| `mvn ... -Dgroups=smoke` | Chỉ chạy các test gắn `@Tag("smoke")` |
| `actions/upload-artifact@v4` | Lưu báo cáo Extent/Surefire và ảnh chụp vào Artifacts |
| `if: always()` | Vẫn thu thập minh chứng khi test thất bại |
| `concurrency.cancel-in-progress` | Hủy lần chạy cũ khi push liên tiếp |

Chi tiết đầy đủ: `docs/Y5_CICD.md`.

---

## Giai đoạn 5 - Tối ưu & Review

### 5.1. Prompt review

```text
Hãy review bộ test JUnit/Selenium và workflow GitHub Actions của dự án.
Tập trung vào: độ ổn định, tốc độ, khả năng bảo trì, bảo mật, chất lượng báo cáo.
Trả về danh sách đề xuất theo mức ưu tiên và lý do.
```

### 5.2. Đề xuất của AI và quyết định

| STT | Đề xuất của AI | Quyết định | Lý do |
|---|---|---|---|
| 1 | Thay `Thread.sleep` bằng `WebDriverWait` | Áp dụng | Giảm flaky, tăng tốc test |
| 2 | Dùng `@Tag("smoke")` cho luồng trọng yếu | Áp dụng | CI chạy nhanh khi cần xác nhận nhanh |
| 3 | Dùng `@TempDir` cho dữ liệu JSON | Áp dụng | Không làm bẩn `data/users.json` thật |
| 4 | Thêm ExtentReports để có báo cáo HTML | Áp dụng | Đáp ứng Y5, dễ đọc kết quả |
| 5 | Chụp ảnh và đính kèm vào báo cáo | Áp dụng | Minh chứng trực quan cho E2E |
| 6 | Cache Maven trong CI | Áp dụng | Giảm thời gian build |
| 7 | Chạy song song toàn bộ test để nhanh hơn | Không áp dụng | E2E dùng chung cổng/dữ liệu, dễ tranh chấp; ưu tiên ổn định |
| 8 | Xóa `data/users.json` trước mỗi test | Không áp dụng | Có thể ảnh hưởng dữ liệu thật; dùng `@TempDir` an toàn hơn |

### 5.3. Kết quả sau tối ưu

- Thêm `ExtentReportExtension` tự động đăng ký qua `META-INF/services`.
- Báo cáo HTML: `target/extent-reports/index.html`.
- Smoke group: 6 test E2E trọng yếu, chạy khoảng 18 giây trên máy local.
- Toàn bộ suite: 81 lượt test, PASS 100%.

---

## Phụ lục - Prompt log nhanh

| Mã | Ngày | Công cụ / model | Mục đích | Prompt tóm tắt | Kết quả |
|---|---|---|---|---|---|
| P-01 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | Test Plan + RAG | "Senior QA... business rule... sinh Test Plan + test case" | `docs/Y2_TEST_PLAN.md` |
| P-02 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | Test case chi tiết | "Sinh test case theo EP/BVA/decision table/state transition" | `docs/Y2_TEST_CASES.md` |
| P-03 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | Page Object | "Sinh POM Selenium, không Thread.sleep, chờ stale" | `src/test/.../pages/*` |
| P-04 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | Debug | "Phân tích StaleElementReferenceException" | `waitForRefresh` |
| P-05 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | GitHub Actions | "Sinh workflow push/PR + smoke + artifacts" | `.github/workflows/ci.yml` |
| P-06 | 08/12/2026 | opencode / deepseek-v4.1-flash-free | Review | "Review test + CI, đề xuất cải tiến" | Mục 5 |
