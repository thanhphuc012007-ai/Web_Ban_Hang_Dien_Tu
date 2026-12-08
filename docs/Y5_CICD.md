# Y5 - CI/CD VỚI GITHUB ACTIONS

**Workflow:** `.github/workflows/ci.yml`  
**Tên workflow:** `CI - Build & Automated Test`

---

## 1. Kích hoạt (Triggers)

| Sự kiện | Mục đích |
|---|---|
| `push` | Tự động chạy test cho mọi lần đẩy mã nguồn |
| `pull_request` | Kiểm tra chất lượng trước khi merge |
| `workflow_dispatch` | Chạy tay, có thể chọn nhóm `full` hoặc `smoke` |

Khi chạy tay: **Actions -> CI - Build & Automated Test -> Run workflow -> chọn `smoke`/`full`**.

## 2. Các bước trong job

1. **Checkout source code** - `actions/checkout@v4`.
2. **Set up JDK 21** - `actions/setup-java@v4`, distribution Temurin, cache Maven.
3. **Set up Google Chrome & ChromeDriver** - `browser-actions/setup-chrome@v2` với `install-chromedriver: true`.
4. **Configure Selenium browser** - xuất `CHROME_BIN`, `SE_CHROME_BIN`, `CHROMEDRIVER_PATH`; symlink `google-chrome`/`google-chrome-stable`.
5. **Run tests**
   - `full`: `mvn -B -ntp clean test -Dwebdriver.chrome.driver="$CHROMEDRIVER_PATH"`
   - `smoke`: `mvn -B -ntp clean test -Dgroups=smoke -Dwebdriver.chrome.driver="$CHROMEDRIVER_PATH"`
6. **Show test summary** - ghi các dòng `Tests run` vào `$GITHUB_STEP_SUMMARY`.
7. **Upload artifacts** (`if: always()`)
   - `test-reports-<run>-<group>`: `target/extent-reports/` + `target/surefire-reports/`.
   - `selenium-screenshots-<run>-<group>`: `test-screenshots/`.

## 3. Nhóm smoke

Các test được gắn `@Tag("smoke")` gồm 6 luồng trọng yếu:

| Test | Luồng |
|---|---|
| `AuthSeleniumE2ETest#test03_registerSuccessRedirectLogin` | Đăng ký thành công |
| `AuthSeleniumE2ETest#test06_loginWithUsernameSuccess` | Đăng nhập bằng username |
| `AuthSeleniumE2ETest#test07_loginByEmailAndLogout` | Đăng nhập bằng email + đăng xuất |
| `ProductSeleniumE2ETest#test01_readProductList` | Đọc danh sách sản phẩm |
| `ProductSeleniumE2ETest#test02_searchExistingProduct` | Tìm kiếm sản phẩm |
| `ProductSeleniumE2ETest#test09_createProductSuccess` | Tạo sản phẩm mới |

Chạy local:

```powershell
mvn test -Dgroups=smoke
```

Các tag khác: `unit`, `repository`, `integration`, `e2e`. Có thể loại trừ E2E khi cần:

```powershell
mvn test -DexcludedGroups=e2e
```

## 4. Báo cáo Extent

- Lớp `com.electronicstore.support.ExtentReportExtension` tự động đăng ký qua:
  - `src/test/resources/META-INF/services/org.junit.jupiter.api.extension.Extension`
  - `src/test/resources/junit-platform.properties` (`junit.jupiter.extensions.autodetection.enabled=true`)
- Báo cáo HTML: `target/extent-reports/index.html`.
- Ảnh Selenium được đính kèm vào từng test nhờ `ExtentReportExtension.attachScreenshot(...)`.
- Báo cáo Surefire XML/TXT: `target/surefire-reports/`.

## 5. Artifacts trên GitHub

Sau mỗi lần chạy, vào **Actions -> chọn run -> Artifacts** để tải:

- `test-reports-<run>-<group>.zip`: mở `extent-reports/index.html` để xem báo cáo trực quan.
- `selenium-screenshots-<run>-<group>.zip`: ảnh minh chứng các bước E2E.

## 6. Bảo mật và ổn định

- `permissions: contents: read`: chỉ cấp quyền đọc mã nguồn.
- Không lưu secret/token trong workflow.
- `concurrency` + `cancel-in-progress`: tránh nhiều run chồng chéo trên cùng nhánh.
- `timeout-minutes: 30`: tránh job treo vô hạn.
- Dùng action chính thức (`actions/*`, `browser-actions/setup-chrome`).

## 7. Xử lý sự cố thường gặp

| Hiện tượng | Nguyên nhân | Cách xử lý |
|---|---|---|
| Chrome/ChromeDriver không tìm thấy | Runner thiếu trình duyệt/driver | Kiểm tra bước `setup-chrome` và `install-chromedriver` |
| `SessionNotCreatedException` | Chrome và driver lệch phiên bản | Dùng `browser-actions/setup-chrome@v2` thay vì driver cố định |
| Test E2E fail do timeout | Trang render chậm | Tăng timeout trong `WebDriverFactory` hoặc chờ điều kiện cụ thể hơn |
| Không thấy artifact | Bước upload bị bỏ qua | Đảm bảo `if: always()` và đúng đường dẫn |
