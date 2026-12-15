# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu:** Kiểm chứng hệ thống **Course Hub Mini** theo đúng đặc tả nghiệp vụ chuẩn `BUSINESS_RULES.md`, phát hiện trung thực các lỗi nghiệp vụ, lỗ hổng bảo mật và lỗi giao diện mà không can thiệp mã nguồn DEV (`src/main/`).
- **Phạm vi kiểm thử (35 Test Cases):**
  - **JUnit 5 (`com.demo.junit` — 15 TC):** `AuthService`, `CourseService`, `TuitionService`.
  - **TestNG + Mockito (`com.demo.testng` — 10 TC, gồm 5 `smoke`):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `CourseServlet`.
  - **Selenium WebDriver 4 + POM (`com.demo.selenium` — 10 TC):** Luồng Đăng ký (`/register`), Đăng nhập (`/login`), CRUD + Tìm kiếm + Đăng xuất (`/courses`).
- **Công cụ & Môi trường:** Java 17, Apache Maven 3.9+, Embedded Tomcat 10.1, JUnit 5.11, TestNG 7.10, Mockito 5.14, Selenium WebDriver 4.27 (Chrome / Headless Chrome), Extent Reports 5.1, GitHub Actions.
- **Chiến lược dữ liệu test:**
  - JUnit 5 gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập hoàn toàn giữa các test case.
  - TestNG dùng Mockito mock các đối tượng Servlet (`HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`) và tầng Service.
  - Selenium sinh dữ liệu động theo 6 chữ số cuối timestamp (`usr_<6số>`, `CS-<6số>` khớp regex `^[A-Z0-9-]{3,15}$`) để chạy lại nhiều lần liên tiếp không lỗi trùng dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail:**
  - Hoàn thành 35 Test Cases (≥ 28 TC yêu cầu).
  - Nhóm `smoke` (`mvn test -Ptestng -Dgroups=smoke`) đạt **100% Pass (5/5)**.
  - Các trường hợp Fail phát sinh do sai khác giữa `src/main/` và `BUSINESS_RULES.md` được ghi nhận trung thực là **Bug DEV** kèm báo cáo và screenshot.

### Bảng trình bày / bảo vệ (Yêu cầu 6)
| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | 15 TC (`TC_JU_01` – `TC_JU_15`, 47 lượt chạy) | 10 TC (`TC_NG_01` – `TC_NG_10`, gồm 5 `smoke`) | 10 TC (`TC_SE_01` – `TC_SE_10`: 2 Register, 3 Login, 5 Courses) |
| **Các class đã code** | `AuthServiceTest`, `CourseServiceTest`, `TuitionServiceTest` | `AuthServletTestNG`, `CourseServletTestNG`, `ExtentTestNGListener`, `testng.xml` | `BasePage`, `LoginPage`, `RegisterPage`, `CoursesPage`, `SeleniumReportHelper`, `CourseHubSeleniumTest` |
| **Kết quả & Report** | `mvn test -Pjunit`: 46 Pass / 1 Fail (Bug #1) + Surefire Report | Smoke: 5/5 Pass; Full: 9 Pass / 1 Fail (Bug #2) + `testng-extent-report.html` | `mvn test -Pselenium`: 9 Pass / 1 Fail (Bug #3) + `selenium-extent-report.html` + Screenshots |

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG Phân tích `BUSINESS_RULES.md` & Thiết kế 35 Test Cases
- **Prompt đã dùng:**
  > *"Nạp `BUSINESS_RULES.md` làm ngữ cảnh duy nhất. Hãy thiết kế đúng 35 Test Cases cho ứng dụng Course Hub Mini chia rõ 3 tầng: 15 JUnit 5 (Service), 10 TestNG (Servlet có tag smoke/regression), 10 Selenium POM (E2E UI). Áp dụng phân vùng tương đương, giá trị biên (mật khẩu 5/6/32/33, học phí 0/50.000.000, số chỗ 0/200, bậc giảm giá 1-2/3-5/≥6 học viên, ngưỡng `afterBulk` của `EARLY20` và `ALUMNI10`) và negative test."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI liệt kê đủ khung 35 Test Cases bám sát từng mã quy tắc `BR-AUTH-*`, `BR-COURSE-*`, `BR-TUITION-*`.
  - **Hiệu chỉnh:** Bổ sung riêng `TC_JU_15` kiểm tra ngưỡng chéo `subtotal >= 2.000.000` nhưng `afterBulk < 2.000.000` cho `EARLY20`, bổ sung `TC_NG_10` kiểm tra bảo mật `POST /courses` chưa đăng nhập và chuẩn hóa mã khóa học động `CS-<6số>` cho Selenium.

### Giai đoạn 2: Sinh Page Object & Test Script (JUnit 5, TestNG, Selenium POM)
- **Prompt đã dùng:**
  > *"Sinh code JUnit 5 (`AuthServiceTest`, `CourseServiceTest`, `TuitionServiceTest`), TestNG (`AuthServletTestNG`, `CourseServletTestNG`, `ExtentTestNGListener`) và Selenium POM (`BasePage`, `LoginPage`, `RegisterPage`, `CoursesPage`, `SeleniumReportHelper`, `CourseHubSeleniumTest`). Dùng `@ParameterizedTest` + `@CsvSource`, `@BeforeMethod(alwaysRun = true)`, `WebDriverWait` (không dùng `Thread.sleep`), và tích hợp `ExtentReports` + chụp screenshot."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - Đã kiểm tra và khớp chính xác 100% ID HTML (`#course-form`, `#course-id`, `#btn-save`, `#course-table`, `tr[data-course-code]`, `#btn-edit-{id}`, `#btn-delete-{id}`) với `courses.jsp`, `login.jsp`, `register.jsp`.
  - Bổ sung cơ chế tự kiểm tra cổng `8080` trong `@BeforeAll` của `CourseHubSeleniumTest` để chạy mượt cả khi đã bật hoặc chưa bật `AppServer`.

### Giai đoạn 3: Debug Stack Trace & Xử lý bất đồng bộ
- **Lỗi đồng bộ UI thường gặp & Cách khắc phục:**
  - Khi bấm `#btn-login`, `#btn-save` hoặc `#btn-delete-{id}`, nếu đọc `driver.getCurrentUrl()` hoặc `findElements(lblSuccess)` ngay lập tức sẽ xảy ra race condition trước khi trình duyệt kịp tải lại DOM.
  - **Giải pháp:** Bổ sung `waitUrlContains(...)` trong `BasePage` và `waitForFeedback()` (chờ `#success-msg` hoặc `#error-msg` xuất hiện) trong `CoursesPage`, giúp 9/10 kịch bản Selenium Pass ổn định và chỉ còn đúng `TC_SE_08` Fail do Bug DEV #3.

### Giai đoạn 4: Sinh & Giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`)
- **Thiết kế Workflow:**
  - Kích hoạt tự động khi `push` / `pull_request` và hỗ trợ chạy tay (`workflow_dispatch`).
  - Cài JDK 17 + cache Maven, biên dịch trước (`mvn -B test-compile`), chạy cổng chất lượng `mvn -B test -Ptestng -Dgroups=smoke` (bắt buộc 5/5 Pass).
  - **Tối ưu khởi chạy `AppServer` trên CI:** Thay vì chạy `mvn exec:java &` (dễ bị timeout 30s do phải tải `exec-maven-plugin` trên runner mới), workflow dùng `mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt` rồi chạy trực tiếp `java -cp "target/classes:$(cat target/cp.txt)" com.demo.AppServer` ở nền và chờ tối đa 60s qua `curl -sf http://localhost:8080/login`.
  - Chạy Selenium với `-Dheadless=true`, dừng `AppServer` và upload toàn bộ `target/surefire-reports/` + `target/reports/` (Extent Report & Screenshots) lên **GitHub Actions Artifacts** (`if: always()`).

### Giai đoạn 5: AI Code Review & Đối soát 3 Bug thực tế trong `src/main/`
- **AI Code Review & Quyết định tiếp thu:**
  - Tiếp thu: tách riêng `SeleniumReportHelper` và `ExtentTestNGListener`, dùng `ExpectedConditions.or(...)` thay `Thread.sleep()`, dùng dữ liệu động chống trùng lặp khi chạy lại.
- **3 Bug thực tế phát hiện được (Fail trung thực theo `BUSINESS_RULES.md`, không sửa `src/main/`):**
  1. **Bug #1 (`BR-TUITION-03` — `TuitionService.java` dòng 44):** Kiểm tra điều kiện áp dụng mã `EARLY20` trên `subtotal >= 2_000_000` thay vì `afterBulk >= 2_000_000` → `TC_JU_15` (`700.000 x 3`, `afterBulk = 1.890.000`) kỳ vọng `1.890.000`, hệ thống trả `1.512.000`.
  2. **Bug #2 (`BR-COURSE-01` — `CourseServlet.java` `doPost()` dòng 46–50):** Thiếu kiểm tra `isAuthenticated(req)` ở `POST /courses`, cho phép request chưa đăng nhập xóa/thêm khóa học thay vì redirect `/login` → `TC_NG_10` Fail.
  3. **Bug #3 (`BR-COURSE-07` — `courses.jsp` dòng 53 vs `CourseServlet.java` dòng 58):** Input ẩn `#course-id` đặt `name="courseId"` trong khi `CourseServlet.doPost()` đọc `req.getParameter("id")`, làm thao tác Cập nhật rơi vào nhánh Thêm mới và báo lỗi `"Mã khóa học đã tồn tại"` → `TC_SE_08` Fail kèm screenshot `TC_SE_08_update_fail_*.png`.
