# Y2 - BỘ TEST CASE CHI TIẾT

**Dự án:** Electronic Store - Spring Boot MVC + Thymeleaf + JSON  
**Điều kiện chung:** JDK 21, Maven, Chrome + ChromeDriver (Selenium Manager)  
**Dữ liệu test:** Repository dùng `@TempDir`; E2E dùng cổng ngẫu nhiên, không ghi vào `data/users.json` thật  
**Trạng thái:** PASS - đã thực thi toàn bộ suite ngày 08/12/2026 (81/81 lượt test tự động, 0 failure, 0 error)

> Quy ước mã: `REG` = đăng ký, `LOG` = đăng nhập/đăng xuất, `REPO` = lưu trữ JSON, `PRD-R` = đọc/tìm kiếm/lọc sản phẩm, `PRD-C` = thêm mới sản phẩm.

---

## 1. Nhóm Đăng ký tài khoản (29 test case)

| ID | Test case | Kỹ thuật | Dữ liệu / bước | Kết quả mong đợi | Tự động hóa |
|---|---|---|---|---|---|
| REG-01 | Form đăng ký hợp lệ không phát sinh lỗi | Phân vùng hợp lệ | Full name `Nguyễn Văn An`; email `an.nguyen@example.com`; username `nguyenvanan`; mật khẩu `Secret123`; xác nhận `Secret123` | `BindingResult` không có lỗi | `AuthServiceTest#validateRegistration_validForm_hasNoErrors` |
| REG-02 | Email sai định dạng bị báo lỗi | Phân vùng tương đương | 5 giá trị: `abc`, `a@`, `a@b`, `a b@c.com`, `a@b.c` | Mỗi giá trị tạo lỗi tại field `email` | `AuthServiceTest#validateRegistration_invalidEmail_addsEmailError` (5 lượt) |
| REG-03 | Email đã tồn tại bị báo lỗi | Phân vùng không hợp lệ | Repository đã có `an.nguyen@example.com`; đăng ký lại cùng email | Lỗi `email.exists` tại field `email` | `AuthServiceTest#validateRegistration_duplicateEmail_addsEmailExistsError` |
| REG-04 | Username chứa khoảng trắng bị báo lỗi | Phân vùng không hợp lệ | Username `nguyen van an` | Lỗi `username.spaces` tại field `username` | `AuthServiceTest#validateRegistration_usernameWithSpaces_addsUsernameError` |
| REG-05 | Username đã tồn tại bị báo lỗi | Phân vùng không hợp lệ | Repository đã có `nguyenvanan`; đăng ký lại cùng username | Lỗi `username.exists` tại field `username` | `AuthServiceTest#validateRegistration_duplicateUsername_addsUsernameExistsError` |
| REG-06 | Mật khẩu dưới 8 ký tự | Giá trị biên | Mật khẩu `1234567` (7 ký tự) | Lỗi `password.size` tại field `password` | `AuthServiceTest#validateRegistration_shortPassword_addsPasswordSizeError` |
| REG-07 | Xác nhận mật khẩu không khớp | Phân vùng không hợp lệ | Mật khẩu `Secret123`; xác nhận `Secret124` | Lỗi tại field `confirmPassword` | `AuthServiceTest#validateRegistration_passwordMismatch_addsConfirmPasswordError` |
| REG-08 | Đăng ký hợp lệ mã hóa BCrypt và lưu user | Luồng nghiệp vụ | Gọi `register` với dữ liệu hợp lệ có khoảng trắng hai đầu | Input được trim; password lưu dạng `$2...`; `save` được gọi 1 lần | `AuthServiceTest#register_validForm_encodesPasswordAndSavesUser` |
| REG-09 | Đăng ký thiếu họ tên | Phân vùng không hợp lệ | `fullName = null` | Ném `IllegalArgumentException`, không lưu | `AuthServiceTest#register_blankFullName_throwsException` |
| REG-10 | Đăng ký email sai định dạng | Phân vùng không hợp lệ | `email = invalid-email` | Ném `IllegalArgumentException` | `AuthServiceTest#register_invalidEmail_throwsException` |
| REG-11 | Đăng ký username có khoảng trắng | Phân vùng không hợp lệ | `username = nguyen van an` | Ném `IllegalArgumentException` | `AuthServiceTest#register_usernameWithSpaces_throwsException` |
| REG-12 | Đăng ký mật khẩu ngắn | Giá trị biên | `password = 1234567` | Ném `IllegalArgumentException` | `AuthServiceTest#register_shortPassword_throwsException` |
| REG-13 | Đăng ký xác nhận mật khẩu sai | Phân vùng không hợp lệ | `confirmPassword` khác `password` | Ném `IllegalArgumentException` | `AuthServiceTest#register_mismatchedConfirmPassword_throwsException` |
| REG-14 | Đăng ký trùng email | Phân vùng không hợp lệ | Repository đã có email | Ném `IllegalArgumentException` | `AuthServiceTest#register_duplicateEmail_throwsException` |
| REG-15 | Đăng ký trùng username | Phân vùng không hợp lệ | Repository đã có username | Ném `IllegalArgumentException` | `AuthServiceTest#register_duplicateUsername_throwsException` |
| REG-16 | GET `/register` cho khách | Luồng giao diện | Gửi GET `/register` không có session | HTTP 200, view `register`, model có `registerForm`, `categories` | `AuthControllerIntegrationTest$RegisterFlowTests#showRegisterPage_guest_returnsRegisterView` |
| REG-17 | GET `/register` khi đã đăng nhập | Chuyển trạng thái | Session có `UserSession` | Redirect `/` | `AuthControllerIntegrationTest$RegisterFlowTests#showRegisterPage_loggedInUser_redirectsHome` |
| REG-18 | Đăng ký hợp lệ qua Controller | Tích hợp | POST đủ 5 trường hợp lệ | Redirect `/login`, flash `successMessage`; JSON có 1 user, mật khẩu BCrypt khớp | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_validInput_savesUserWithBcryptAndRedirectsToLogin` |
| REG-19 | Đăng ký trùng email (khác hoa/thường) | Phân vùng + tích hợp | Email `AN.NGUYEN@example.com` khi đã có `an.nguyen@example.com` | View `register`, lỗi field `email`, giữ fullName/email/username, xóa mật khẩu | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_duplicateEmail_returnsRegisterWithFieldError` |
| REG-20 | Đăng ký trùng username (khác hoa/thường) | Phân vùng + tích hợp | Username `NguyenVanAn` khi đã có `nguyenvanan` | View `register`, lỗi field `username`, không lưu thêm | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_duplicateUsername_returnsRegisterWithFieldError` |
| REG-21 | Đăng ký thiếu toàn bộ trường | Bảng quyết định R1 | POST các trường rỗng | View `register`, lỗi tại 5 field, có `errorMessage` | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_blankFields_returnsRegisterWithAllFieldErrors` |
| REG-22 | Email sai định dạng qua Controller | Phân vùng | POST email `email-khong-hop-le` | Lỗi field `email` | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_invalidEmail_returnsRegisterWithEmailError` |
| REG-23 | Username có khoảng trắng qua Controller | Phân vùng | POST username `nguyen van an` | Lỗi field `username` | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_usernameWithSpaces_returnsRegisterWithUsernameError` |
| REG-24 | Mật khẩu ngắn qua Controller | Giá trị biên | POST mật khẩu `123` | Lỗi field `password` | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_shortPassword_returnsRegisterWithPasswordError` |
| REG-25 | Xác nhận mật khẩu sai qua Controller | Phân vùng | POST mật khẩu `Secret123`, xác nhận `Secret124` | Lỗi field `confirmPassword`; form xóa trống 2 ô mật khẩu | `AuthControllerIntegrationTest$RegisterFlowTests#processRegister_mismatchedConfirmPassword_returnsRegisterAndClearsPasswords` |
| REG-26 | Mở trang đăng ký trên Chrome | E2E | Điều hướng `/register` | Tiêu đề chứa `Đăng ký`; form hiển thị; chụp `01_register_page.png` | `AuthSeleniumE2ETest#test01_openRegisterPage` |
| REG-27 | Hiển thị 5 lỗi validation trên UI | E2E + bảng quyết định R1,R2,R4,R6 | Submit fullName rỗng, email sai, username có khoảng trắng, mật khẩu `123`, xác nhận `456` | `#errorAlert` hiển thị; đúng 5 phần tử `.field-error`; chụp ảnh | `AuthSeleniumE2ETest#test02_registerValidationErrors` |
| REG-28 | Đăng ký thành công chuyển sang `/login` | E2E | Nhập dữ liệu hợp lệ và submit | URL chứa `/login`; `#successAlert` có `Đăng ký tài khoản thành công`; repository có 1 user; chụp ảnh | `AuthSeleniumE2ETest#test03_registerSuccessRedirectLogin` |
| REG-29 | Trùng email/username hiển thị đúng lỗi trên UI | E2E | Đăng ký thành công, sau đó đăng ký lại email và username | Lỗi `Email này đã được đăng ký`; lỗi `Tên đăng nhập này đã tồn tại`; chụp 2 ảnh | `AuthSeleniumE2ETest#test04_registerDuplicateEmailAndUsername` |

---

## 2. Nhóm Đăng nhập / Đăng xuất (18 test case)

| ID | Test case | Kỹ thuật | Dữ liệu / bước | Kết quả mong đợi | Tự động hóa |
|---|---|---|---|---|---|
| LOG-01 | Đăng nhập đúng bằng username (có khoảng trắng hai đầu) | Phân vùng hợp lệ | ` nguyenvanan ` + `Secret123` | Trả `UserSession`; username được trim | `AuthServiceTest$AuthenticateTests#authenticate_validUsernameAndPassword_returnsUserSession` |
| LOG-02 | Đăng nhập đúng bằng email | Phân vùng hợp lệ | `an.nguyen@example.com` + `Secret123` | Trả `UserSession` | `AuthServiceTest$AuthenticateTests#authenticate_validEmailAndPassword_returnsUserSession` |
| LOG-03 | Đăng nhập sai mật khẩu | Phân vùng không hợp lệ | `nguyenvanan` + `WrongPass123` | `Optional.empty()` | `AuthServiceTest$AuthenticateTests#authenticate_wrongPassword_returnsEmpty` |
| LOG-04 | Đăng nhập tài khoản chưa đăng ký | Phân vùng không hợp lệ | `unknown` + `Secret123` | `Optional.empty()` | `AuthServiceTest$AuthenticateTests#authenticate_unknownUser_returnsEmpty` |
| LOG-05 | Username/email rỗng hoặc null | Giá trị biên | 3 lượt: chuỗi rỗng, khoảng trắng, `null` | `Optional.empty()` | `AuthServiceTest$AuthenticateTests#authenticate_blankUsernameOrEmail_returnsEmpty` |
| LOG-06 | Mật khẩu rỗng hoặc null | Giá trị biên | 3 lượt: chuỗi rỗng, khoảng trắng, `null` | `Optional.empty()` | `AuthServiceTest$AuthenticateTests#authenticate_blankPassword_returnsEmpty` |
| LOG-07 | Mật khẩu lưu trữ bị null | Phòng thủ | User có `password = null` | `Optional.empty()`, không ném exception | `AuthServiceTest$AuthenticateTests#authenticate_nullStoredPassword_returnsEmpty` |
| LOG-08 | GET `/login` cho khách | Luồng giao diện | GET `/login` | HTTP 200, view `login`, model có `loginForm` | `AuthControllerIntegrationTest$LoginFlowTests#showLoginPage_guest_returnsLoginView` |
| LOG-09 | GET `/login` khi đã đăng nhập | Chuyển trạng thái | Session có `UserSession` | Redirect `/` | `AuthControllerIntegrationTest$LoginFlowTests#showLoginPage_loggedInUser_redirectsHome` |
| LOG-10 | Đăng nhập thiếu trường | Bảng quyết định | POST username/email rỗng hoặc mật khẩu rỗng | View `login`, lỗi field tương ứng, có `errorMessage` | `AuthControllerIntegrationTest$LoginFlowTests#processLogin_blankFields_returnsLoginWithFieldErrors` |
| LOG-11 | Đăng nhập đúng bằng username tạo session | Tích hợp + chuyển trạng thái | `nguyenvanan` + `Secret123` | Redirect `/`, session có `SESSION_USER_KEY` | `AuthControllerIntegrationTest$LoginFlowTests#processLogin_validUsername_createsSessionAndRedirectsHome` |
| LOG-12 | Đăng nhập bằng email (khác hoa/thường) | Tích hợp | `AN.NGUYEN@EXAMPLE.COM` + `Secret123` | Đăng nhập thành công, session được tạo | `AuthControllerIntegrationTest$LoginFlowTests#processLogin_validEmail_createsSessionAndRedirectsHome` |
| LOG-13 | Sai mật khẩu hoặc tài khoản chưa tồn tại | Tích hợp | 2 lượt dữ liệu sai | View `login`, có `errorMessage`, không tạo session | `AuthControllerIntegrationTest$LoginFlowTests#processLogin_wrongPasswordOrUnknownUser_returnsLoginWithError` |
| LOG-14 | Đăng xuất hủy session | Chuyển trạng thái | Có session, gọi POST `/logout` | Redirect `/`, session bị invalidate | `AuthControllerIntegrationTest$LoginFlowTests#logout_invalidatesSessionAndRedirectsHome` |
| LOG-15 | Đọc lại repository sau khởi động vẫn đăng nhập được | BR-11 | Tạo user, gọi `userRepository.init()` rồi đăng nhập | Đăng nhập thành công | `AuthControllerIntegrationTest$LoginFlowTests#login_afterRepositoryReload_succeeds` |
| LOG-16 | Đăng nhập sai hiển thị lỗi trên UI | E2E | Đăng ký user rồi đăng nhập `WrongPass123` | `#errorAlert` chứa `không chính xác`; mật khẩu bị xóa; chụp ảnh | `AuthSeleniumE2ETest#test05_loginFailed` |
| LOG-17 | Đăng nhập thành công bằng username trên UI | E2E | Đăng nhập `nguyenvanan` + `Secret123` | URL `/`; `#userGreeting` chứa họ tên; nút đăng xuất hiển thị; chụp ảnh | `AuthSeleniumE2ETest#test06_loginWithUsernameSuccess` |
| LOG-18 | Đăng nhập bằng email và đăng xuất | E2E + chuyển trạng thái | Đăng nhập bằng email, sau đó bấm `#logoutBtn` | Hiển thị lời chào; đăng xuất quay về khách, có `#successAlert`; chụp 2 ảnh | `AuthSeleniumE2ETest#test07_loginByEmailAndLogout` |

---

## 3. Nhóm Lưu trữ JSON (4 test case)

| ID | Test case | Kỹ thuật | Dữ liệu / bước | Kết quả mong đợi | Tự động hóa |
|---|---|---|---|---|---|
| REPO-01 | Tự tạo thư mục/file khi chưa tồn tại | Phòng thủ | Trỏ repository vào thư mục con chưa có; gọi `init()` | Thư mục cha và `users.json` được tạo, nội dung `[]` | `UserRepositoryTest#init_createsStorageFileWhenMissing` |
| REPO-02 | File JSON rỗng được phục hồi an toàn | Giá trị biên | Ghi file rỗng; gọi `findAll()` | Trả danh sách rỗng, file được ghi lại `[]` | `UserRepositoryTest#findAll_blankFile_recoversAsEmptyList` |
| REPO-03 | Lưu nhiều user, tự tăng ID và đọc lại sau khởi động | Luồng nghiệp vụ | Lưu 2 user, tạo instance repository mới và `init()` | ID tăng dần, không mất user cũ, dữ liệu đọc lại đúng | `UserRepositoryTest#save_persistsMultipleUsersAndReloadsAcrossInstances` |
| REPO-04 | Tìm kiếm username/email không phân biệt hoa/thường, an toàn với null | Phân vùng | Tìm `AN@EXAMPLE.COM`, `NGUYENVANAN`, `null` | Tìm thấy đúng user; `null` trả `Optional.empty()` | `UserRepositoryTest#lookupMethods_areCaseInsensitiveAndSafeOnNull` |

---

## 4. Nhóm Đọc / Tìm kiếm / Lọc sản phẩm (10 test case)

| ID | Test case | Kỹ thuật | Dữ liệu / bước | Kết quả mong đợi | Tự động hóa |
|---|---|---|---|---|---|
| PRD-R01 | Trang chủ hiển thị danh sách sản phẩm | Luồng giao diện | Mở `/` | Tối thiểu 12 sản phẩm; section count chứa `sản phẩm`; có tên sản phẩm | `ProductSeleniumE2ETest#test01_readProductList` |
| PRD-R02 | Tìm kiếm có kết quả | Phân vùng hợp lệ | Nhập `MacBook` | Đúng 1 sản phẩm chứa `MacBook` | `ProductSeleniumE2ETest#test02_searchExistingProduct` |
| PRD-R03 | Tìm kiếm không có kết quả | Phân vùng không hợp lệ | Nhập `SanPhamKhongTonTaiY4` | 0 sản phẩm; empty state hiển thị | `ProductSeleniumE2ETest#test03_searchNotExistingProduct` |
| PRD-R04 | Tìm kiếm không phân biệt hoa/thường | Phân vùng | Nhập `macbook` | Đúng 1 sản phẩm `MacBook` | `ProductSeleniumE2ETest#test04_searchCaseInsensitive` |
| PRD-R05 | Lọc theo danh mục Laptop | Phân vùng danh mục | Bấm pill `Laptop` | Đúng 2 sản phẩm, tất cả category `Laptop` | `ProductSeleniumE2ETest#test05_filterByCategory` |
| PRD-R06 | Kết hợp lọc và tìm kiếm | Pairwise | `category=Tai nghe`, `keyword=Sony` | Đúng 1 sản phẩm chứa `Sony` | `ProductSeleniumE2ETest#test06_filterAndSearchTogether` |
| PRD-R07 | Admin hiển thị danh sách và 7 danh mục | Luồng giao diện | GET `/admin/products` | View `admin/product-list`; >=12 sản phẩm; 7 danh mục | `AdminProductControllerIntegrationTest#getList_returnsInitialProductListAndCategories` |
| PRD-R08 | Admin tìm kiếm `macbook` | Phân vùng | GET `/admin/products?keyword=macbook` | Đúng 1 sản phẩm chứa `MacBook` | `AdminProductControllerIntegrationTest#getList_searchMacBook_returnsSingleProduct` |
| PRD-R09 | Admin lọc `Laptop` | Phân vùng | GET `/admin/products?category=Laptop` | Đúng 2 sản phẩm, tất cả `Laptop` | `AdminProductControllerIntegrationTest#getList_filterLaptop_returnsOnlyLaptopProducts` |
| PRD-R10 | Admin kết hợp `Tai nghe` + `Sony` | Pairwise | GET `/admin/products?category=Tai nghe&keyword=Sony` | Đúng 1 sản phẩm thương hiệu `Sony` | `AdminProductControllerIntegrationTest#getList_filterCategoryAndKeyword_returnsMatchingProduct` |

---

## 5. Nhóm Thêm mới sản phẩm - Create (12 test case)

| ID | Test case | Kỹ thuật | Dữ liệu / bước | Kết quả mong đợi | Tự động hóa |
|---|---|---|---|---|---|
| PRD-C01 | Mở form thêm sản phẩm | Luồng giao diện | GET `/admin/products/create` | View `admin/product-form`; model có `productForm`, `categories` | `AdminProductControllerIntegrationTest#getCreateForm_returnsFormView` |
| PRD-C02 | Mở form Create trên Chrome | E2E | Điều hướng `/admin/products/create` | Form hiển thị, URL đúng; chụp `y4_07_create_form.png` | `ProductSeleniumE2ETest#test07_openCreateForm` |
| PRD-C03 | Submit form trống | Bảng quyết định | POST `/admin/products/create` không dữ liệu | View form; lỗi tại 7 field bắt buộc; có `errorMessage` | `AdminProductControllerIntegrationTest#postCreate_blankFields_returnsFormWithFieldErrors` |
| PRD-C04 | Submit form trống trên UI | E2E | Mở form Create, bấm submit | `#errorAlert` có nội dung; >=5 lỗi field; chụp ảnh | `ProductSeleniumE2ETest#test08_createValidationErrors` |
| PRD-C05 | Tạo sản phẩm hợp lệ | Luồng nghiệp vụ | POST đủ dữ liệu, ảnh trống, specs 2 dòng | Redirect `/admin/products`; flash thành công; sản phẩm lưu; ảnh mặc định; specs đúng | `AdminProductControllerIntegrationTest#postCreate_validInput_redirectsAndPersistsProduct` |
| PRD-C06 | Tạo sản phẩm hợp lệ trên UI | E2E | Điền form hợp lệ, bật `inStock`, `featured`, submit | Chuyển danh sách admin; thông báo thành công; sản phẩm xuất hiện; chụp ảnh | `ProductSeleniumE2ETest#test09_createProductSuccess` |
| PRD-C07 | Giá bán = 0 vi phạm biên dưới | Giá trị biên | POST `price=0` | Lỗi field `price` | `AdminProductControllerIntegrationTest#postCreate_priceZero_returnsPriceFieldError` |
| PRD-C08 | Giá gốc = -1 vi phạm biên dưới | Giá trị biên | POST `originalPrice=-1` | Lỗi field `originalPrice` | `AdminProductControllerIntegrationTest#postCreate_negativeOriginalPrice_returnsOriginalPriceFieldError` |
| PRD-C09 | Tên sản phẩm 151 ký tự vượt biên trên | Giá trị biên | POST `name` gồm 151 ký tự `A` | Lỗi field `name` | `AdminProductControllerIntegrationTest#postCreate_nameLength151_returnsNameFieldError` |
| PRD-C10 | Mô tả ngắn 256 ký tự vượt biên trên | Giá trị biên | POST `shortDescription` gồm 256 ký tự `A` | Lỗi field `shortDescription` | `AdminProductControllerIntegrationTest#postCreate_shortDescriptionLength256_returnsShortDescriptionFieldError` |
| PRD-C11 | Sản phẩm mới xuất hiện trong danh sách/tìm kiếm admin | Luồng nghiệp vụ | Sau khi tạo, mở `/admin/products`, tìm theo tên | Đúng 1 dòng là sản phẩm vừa tạo; chụp ảnh | `ProductSeleniumE2ETest#test10_createdProductVisibleInAdminList` |
| PRD-C12 | Mở chi tiết sản phẩm vừa tạo | Luồng giao diện | Tìm sản phẩm vừa tạo và mở chi tiết | URL chứa `/products/`; trang chứa tên và thương hiệu; chụp ảnh | `ProductSeleniumE2ETest#test11_openCreatedProductDetail` |

---

## 6. Ma trận truy vết tổng hợp

| Test class | Tag | Số lượt thực thi | Test case tương ứng |
|---|---|---|---|
| `AuthServiceTest` | `unit` | 30 (11 authenticate + 19 register) | REG-01..REG-15, LOG-01..LOG-07 |
| `UserRepositoryTest` | `repository` | 4 | REPO-01..REPO-04 |
| `AuthControllerIntegrationTest` | `integration` | 18 (10 register + 8 login/logout) | REG-16..REG-25, LOG-08..LOG-15 |
| `AdminProductControllerIntegrationTest` | `integration` | 11 | PRD-R07..PRD-R10, PRD-C01, PRD-C03, PRD-C05, PRD-C07..PRD-C10 |
| `AuthSeleniumE2ETest` | `e2e`, `smoke` | 7 | REG-26..REG-29, LOG-16..LOG-18 |
| `ProductSeleniumE2ETest` | `e2e`, `smoke` | 11 | PRD-R01..PRD-R06, PRD-C02, PRD-C04, PRD-C06, PRD-C11, PRD-C12 |
| **Tổng** |  | **81** | **73 test case thiết kế** |

**Ghi chú:** 73 test case thiết kế được kiểm chứng bởi 81 lượt thực thi vì một số test dùng `@ParameterizedTest` (5 mẫu email sai, 3 mẫu username/email rỗng, 3 mẫu mật khẩu rỗng). Nhóm `smoke` gồm 6 test E2E trọng yếu: REG-28, LOG-17, LOG-18, PRD-R01, PRD-R02, PRD-C06.

## 7. Kết quả thực thi

| Lần chạy | Lệnh | Số lượt | Kết quả |
|---|---|---|---|
| Toàn bộ suite | `mvn clean test` | 81 | PASS - 0 failure, 0 error, 0 skipped |
| Smoke group | `mvn test -Dgroups=smoke` | 6 | PASS - 0 failure, 0 error |
| Báo cáo HTML | `target/extent-reports/index.html` | - | Sinh tự động bởi `ExtentReportExtension` |
