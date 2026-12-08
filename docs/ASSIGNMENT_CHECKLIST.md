# CHECKLIST HOÀN THIỆN ASSIGNMENT (Y1 - Y6)

| Yêu cầu | Trạng thái | Minh chứng |
|---|---|---|
| **Y1** Build lại ứng dụng, chạy hoàn chỉnh chức năng | Hoàn thành | Ứng dụng Spring Boot MVC + Thymeleaf + JSON; hướng dẫn chạy tại `README.md` mục 4 |
| **Y2** Thiết kế Test Case & Tài liệu | Hoàn thành | `docs/Y2_TEST_PLAN.md`, `docs/Y2_TEST_CASES.md` (73 test case, 20 business rule RAG) |
| Y2 - Dùng Gen AI + RAG sinh Test Plan + Test Case | Hoàn thành | `docs/AI_EVIDENCE.md` giai đoạn 1 |
| Y2 - Ghi prompt + phiên bản AI + bản chỉnh sửa | Hoàn thành | `docs/AI_EVIDENCE.md` mục 1.1 - 1.3 và phụ lục prompt log |
| **Y3** Cài đặt JUnit, viết test script, thực thi | Hoàn thành | 6 test class, 81 lượt test PASS; báo cáo Extent `target/extent-reports/index.html` |
| **Y4** Selenium đăng ký, đăng nhập, CRUD giao diện | Hoàn thành | `AuthSeleniumE2ETest` (7), `ProductSeleniumE2ETest` (11), Page Object Model, ảnh `test-screenshots/` |
| **Y5** Đưa source lên GitHub + GitHub Actions | Hoàn thành | `.github/workflows/ci.yml`, `docs/Y5_CICD.md` |
| Y5 - Chạy test khi push/pull request | Hoàn thành | Trigger `push`, `pull_request` |
| Y5 - Hỗ trợ group smoke | Hoàn thành | `workflow_dispatch` input + `mvn test -Dgroups=smoke`; 6 test có `@Tag("smoke")` |
| Y5 - Upload report lên Artifacts | Hoàn thành | Upload `target/extent-reports`, `target/surefire-reports`, `test-screenshots` |
| **Y6** Sử dụng AI và ghi chép đầy đủ | Hoàn thành | `docs/AI_EVIDENCE.md`: test design, Page Object, debug, workflow, review |
| Y6 - Prompt + code AI vs code cuối | Hoàn thành | `docs/AI_EVIDENCE.md` giai đoạn 2 (bảng so sánh AI draft vs code cuối) |
| Y6 - Log lỗi + AI hỗ trợ debug | Hoàn thành | `docs/AI_EVIDENCE.md` giai đoạn 3 (`StaleElementReferenceException`) |
| Y6 - Giải thích file YAML | Hoàn thành | `docs/Y5_CICD.md` và `docs/AI_EVIDENCE.md` giai đoạn 4 |
| Y6 - Danh sách đề xuất review + quyết định | Hoàn thành | `docs/AI_EVIDENCE.md` giai đoạn 5 |

## Lệnh xác nhận nhanh

```powershell
mvn clean test                    # 81/81 PASS
mvn test -Dgroups=smoke           # 6/6 PASS
```

## Ghi chú đóng gói nộp bài

Đặt tên file theo quy định: `<Tên>_<Mã môn>_Assignment.zip`  
Ví dụ: `NguyenTanLoc_MOB1014_Assignment.zip` (thay mã môn theo lớp của bạn).

Nội dung nên có: toàn bộ source code, `docs/`, `test-screenshots/`, `README.md`, `pom.xml`, báo cáo `.docx`/`.md` nếu có.
