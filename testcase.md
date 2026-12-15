# Danh sách Test Case — Course Hub Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả thực tế | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **15 TC** *(47 lượt chạy)* | 14 Pass / 1 Fail | `AuthService`, `CourseService`, `TuitionService` |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **10 TC** *(5 `smoke`, 5 `regression`)* | 9 Pass / 1 Fail *(5/5 `smoke` Pass)* | Servlet + Mockito + Extent Report |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **10 TC** *(2 Register, 3 Login, 5 Courses)* | 9 Pass / 1 Fail | E2E UI + Extent Report + Screenshot |
| **Tổng cộng** | **≥ 28** | **35 TC** | **32 Pass / 3 Fail (3 Bug DEV)** | Đối chiếu trung thực theo `BUSINESS_RULES.md` |

---

## 2. JUnit 5 Test Cases (`AuthService`, `CourseService`, `TuitionService` — 15 TC)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_JU_01 | Đăng nhập thành công với tài khoản active (không phân biệt hoa/thường username) | `("admin","Admin123")` và `("  STAFF  ","Staff123")` | Trả về `User` tương ứng (`ADMIN`, `USER`), `active=true` | Trả về đúng `User` cho cả 2 tài khoản | **Pass** |
| TC_JU_02 | Đăng nhập thất bại khi sai mật khẩu, không tồn tại hoặc rỗng/null | `@CsvSource` (8 bộ): sai pass, sai hoa/thường pass, user lạ, `""`, `"   "`, `null` | Trả về `null` cho cả 8 trường hợp | Trả về `null` (8/8) | **Pass** |
| TC_JU_03 | Đăng nhập tài khoản bị khóa (`BR-AUTH-02`) | `username="locked", password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | **Pass** |
| TC_JU_04 | Kiểm tra giá trị biên chính sách mật khẩu (`BR-AUTH-03`) | `@CsvSource` (8 bộ): 5, 6, 32, 33 ký tự, có khoảng trắng, chỉ chữ, chỉ số, `null` | `true` với 6 & 32 ký tự hợp lệ; `false` với các ca vi phạm | Khớp 8/8 trường hợp biên | **Pass** |
| TC_JU_05 | Đăng ký tài khoản hợp lệ & chặn các ca vi phạm ràng buộc | Đăng ký mới `new_student01`; thử trùng `ADMIN`, trùng email, username ngắn, email sai, lệch confirm | Tạo thành công `User` (`role="USER"`, `active=true`); 5 ca lỗi ném `IllegalArgumentException` | Khớp hoàn toàn với Expected Result | **Pass** |
| TC_JU_06 | Thêm khóa học mới hợp lệ + giá trị biên `slots=0`, `tuition=50_000_000` | `code="  cs-006  "`, `name="Playwright Java E2E"`, `tuition=50000000`, `slots=0`, `level="Intermediate"` | Chuẩn hóa `code="CS-006"`, lưu thành công, tổng = 6 khóa học | Lưu thành công, `code="CS-006"`, tổng = 6 | **Pass** |
| TC_JU_07 | Thêm khóa học thất bại khi vi phạm ràng buộc (`BR-COURSE-02..06`) | `@CsvSource` (10 bộ): trùng `CS-001`, mã ngắn/lạ/`null`, tên 1 ký tự, học phí `0`/`50000001`, slots `-1`/`201`, level rỗng | Ném `IllegalArgumentException` cho cả 10 trường hợp | Ném đúng `IllegalArgumentException` (10/10) | **Pass** |
| TC_JU_08 | Cập nhật khóa học thành công & báo lỗi khi ID lạ hoặc trùng mã khác | Update `id=1` giữ mã `cs-001`; update `id=999`; update `id=1` với `code="CS-002"` | Cập nhật `id=1` thành công; 2 ca lỗi ném `IllegalArgumentException` | Khớp hoàn toàn với Expected Result | **Pass** |
| TC_JU_09 | Xóa khóa học tồn tại thành công & lỗi khi xóa ID không tồn tại | `delete(5)` rồi `delete(999)` | `id=5` bị xóa (còn 4 khóa học); `delete(999)` ném `IllegalArgumentException` | Khớp hoàn toàn với Expected Result | **Pass** |
| TC_JU_10 | Tìm kiếm khóa học theo từ khóa rỗng, mã, tên và trình độ (`BR-COURSE-08`) | `null`, `"   "`, `"cs-004"`, `"selenium"`, `"beginner"` | Rỗng -> 5; `"cs-004"` -> 1; `"selenium"` -> 1 (`CS-002`); `"beginner"` -> 2 | Khớp hoàn toàn với Expected Result | **Pass** |
| TC_JU_11 | Tính học phí với đầu vào không hợp lệ (`BR-TUITION-01`, `BR-TUITION-03`) | `@CsvSource` (5 bộ): `baseTuition <= 0`, `students < 1`, `scholarshipCode="INVALID_CODE"` | Ném `IllegalArgumentException` cho cả 5 trường hợp | Ném đúng `IllegalArgumentException` (5/5) | **Pass** |
| TC_JU_12 | Giá trị biên giảm giá theo số học viên (`BR-TUITION-02`) | `@CsvSource` (6 bộ): `baseTuition=1_000_000`, `students` = `1, 2, 3, 5, 6, 10`, `code=null` | Đúng bậc 0% (1-2), 10% (3-5), 15% (≥6) | Khớp 6/6 giá trị biên | **Pass** |
| TC_JU_13 | Kiểm tra mã `ALUMNI10` (dưới ngưỡng, đạt ngưỡng và chạm trần 300.000) | `(900000,1,"ALUMNI10")`, `(1000000,1,"  alumni10  ")`, `(2000000,2,"ALUMNI10")` | `900000`, `900000`, `3700000` (trần giảm `300000`) | `900000`, `900000`, `3700000` | **Pass** |
| TC_JU_14 | Kiểm tra mã `EARLY20` hợp lệ và chạm trần giảm tối đa 800.000 | `(1000000,2,"early20")` và `(2500000,2,"EARLY20")` | `1600000` và `4200000` (trần giảm `800000`) | `1600000` và `4200000` | **Pass** |
| TC_JU_15 | **[BUG #1 — `BR-TUITION-03`]** `EARLY20` khi `subtotal >= 2.000.000` nhưng `afterBulk < 2.000.000` | `baseTuition=700000, students=3, scholarshipCode="EARLY20"` (`subtotal=2100000`, `afterBulk=1890000`) | Không áp dụng `EARLY20` vì `afterBulk < 2.000.000` -> `1890000` | Hệ thống trả về `1512000` vì `TuitionService.java:44` kiểm tra `subtotal` thay vì `afterBulk` | **Fail (Bug DEV)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `CourseServlet` — 10 TC)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :---: | :--- | :--- | :--- | :--- | :---: |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `req.getSession(false)` trả về `null` | Forward về `/WEB-INF/views/login.jsp`, không redirect | Forward đúng `login.jsp` | **Pass** |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | `session.getAttribute("currentUser") != null` | Redirect sang `/courses`, không forward | Redirect đúng `/courses` | **Pass** |
| TC_NG_03 | `smoke` | `LoginServlet.doPost` đăng nhập thành công | `authService.login("admin", "Admin123")` trả về `User` | Lưu `currentUser` vào session và redirect `/courses` | Lưu session & redirect `/courses` đúng | **Pass** |
| TC_NG_04 | `regression` | `LoginServlet.doPost` sai mật khẩu & tài khoản bị khóa | Mock trả về `null` và ném `IllegalStateException("Tài khoản đã bị khóa")` | Gán `error` tương ứng và forward `login.jsp` | Gán đúng `error` & forward `login.jsp` | **Pass** |
| TC_NG_05 | `smoke` | `RegisterServlet.doPost` đăng ký thành công | `authService.register(...)` thành công | Gán `success` và forward `/WEB-INF/views/login.jsp` | Gán `success` & forward `login.jsp` | **Pass** |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` lỗi nghiệp vụ | `authService.register(...)` ném `IllegalArgumentException` | Gán `error`, giữ `username`/`email` và forward `register.jsp` | Giữ đúng `username`/`email`, gán `error`, forward `register.jsp` | **Pass** |
| TC_NG_07 | `smoke` | `LogoutServlet.doGet` đăng xuất | `req.getSession(false)` trả về `session` | Gọi `session.invalidate()` và redirect `/login` | Hủy session & redirect `/login` đúng | **Pass** |
| TC_NG_08 | `smoke` | `CourseServlet.doGet` khi chưa đăng nhập | `req.getSession(false)` trả về `null` | Redirect `/login`, không gọi `courseService` | Redirect `/login`, `verifyNoInteractions(courseService)` pass | **Pass** |
| TC_NG_09 | `regression` | `CourseServlet.doGet` tìm kiếm & `doPost` thêm khóa học khi đã đăng nhập | Session hợp lệ, `keyword="Selenium"`, sau đó `POST action="save"` | Gọi `courseService.search("Selenium")` và `courseService.create(...)`, forward `courses.jsp` | Thực thi đúng cả 2 thao tác & forward `courses.jsp` | **Pass** |
| TC_NG_10 | `regression` | **[BUG #2 — `BR-COURSE-01`]** `CourseServlet.doPost` khi chưa đăng nhập | `req.getSession(false)` là `null`, `action="delete"`, `id="1"` | Phải redirect `/login` và không gọi `courseService` | Không gọi `sendRedirect("/login")`; `CourseServlet.doPost` thiếu check `isAuthenticated(req)` nên vẫn gọi `courseService.delete(1)` | **Fail (Bug DEV)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `courses.jsp` — 10 TC)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| TC_SE_01 | Đăng ký tài khoản mới thành công & đăng nhập lại | Mở `/register` -> nhập `usr_<6số>`, email, `Pass1234` -> bấm `#btn-register` -> đăng nhập lại | Hiển thị `#success-msg` trên `/login`, đăng nhập lại vào được `/courses` | Đăng ký và đăng nhập thành công, lưu screenshot | **Pass** |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` -> nhập `Pass1234` và `Diff9999` -> bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` `"Xác nhận mật khẩu không khớp"` | Hiển thị đúng thông báo lỗi | **Pass** |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/courses`, `#welcome-user` chứa `admin` | Chuyển hướng `/courses` và hiển thị `Xin chào, admin` | **Pass** |
| TC_SE_04 | Đăng nhập thất bại khi sai mật khẩu | Mở `/login` -> nhập `admin` / `WrongPass999` -> bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` chứa `"không đúng"` | Hiển thị đúng lỗi sai mật khẩu | **Pass** |
| TC_SE_05 | Đăng nhập tài khoản bị khóa trên trình duyệt | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Hiển thị `#error-msg` `"Tài khoản đã bị khóa"` | Hiển thị đúng `"Tài khoản đã bị khóa"` | **Pass** |
| TC_SE_06 | Thêm khóa học mới thành công với mã động `CS-xxxxxx` | Đăng nhập `admin` -> điền `#course-form` với `CS-<6số>` -> bấm `#btn-save` | Hiển thị `#success-msg`, bảng `#course-table` có dòng `tr[data-course-code='CS-xxxxxx']` | Thêm thành công, dòng mới xuất hiện trên bảng | **Pass** |
| TC_SE_07 | Tìm kiếm khóa học theo từ khóa trên giao diện | Đăng nhập `admin` -> nhập `"CS-002"` vào `#search-input` -> bấm `#btn-search` | Bảng chỉ còn 1 dòng có mã `CS-002` | Hiển thị đúng 1 dòng `CS-002` | **Pass** |
| TC_SE_08 | **[BUG #3 — `BR-COURSE-07`]** Cập nhật khóa học qua nút Sửa `#btn-edit-{id}` | Bấm nút Sửa trên dòng `CS-xxxxxx` -> đổi tên khóa học -> bấm `#btn-save` | Hiển thị `#success-msg` và cập nhật tên khóa học mới trên bảng | Báo lỗi `#error-msg`: `"Mã khóa học đã tồn tại: CS-xxxxxx"` do `courses.jsp:53` đặt `name="courseId"` trong khi `CourseServlet.java:58` đọc `req.getParameter("id")` | **Fail (Bug DEV)** |
| TC_SE_09 | Xóa khóa học vừa tạo qua nút Xóa `#btn-delete-{id}` | Bấm nút Xóa trên dòng `CS-xxxxxx` | Hiển thị `#success-msg` và dòng `CS-xxxxxx` biến mất khỏi `#course-table` | Xóa thành công, dòng `CS-xxxxxx` không còn trên bảng | **Pass** |
| TC_SE_10 | Đăng xuất và kiểm tra chặn truy cập `/courses` | Bấm `#btn-logout` -> thử truy cập lại `/courses` | Chuyển về `/login`, truy cập `/courses` bị redirect về `/login` | Đăng xuất và chặn truy cập `/courses` đúng đặc tả | **Pass** |
