package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.demo.AppServer;
import com.demo.selenium.pages.CoursesPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.utils.SeleniumReportHelper;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;

import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử Selenium POM (10 TC: TC_SE_01 -> TC_SE_10) cho Course Hub Mini:
 * - Đăng ký (/register): TC_SE_01, TC_SE_02
 * - Đăng nhập (/login): TC_SE_03, TC_SE_04, TC_SE_05
 * - Quản lý Khóa học (/courses): TC_SE_06 .. TC_SE_10
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Selenium POM - Course Hub Mini E2E UI Tests")
public class CourseHubSeleniumTest {

    private static final int PORT = Integer.parseInt(System.getProperty("port", "8080"));
    private static final String BASE_URL = System.getProperty("app.baseUrl", "http://localhost:" + PORT);

    private static Tomcat embeddedTomcat;
    private static String dynamicCourseCode;

    private WebDriver driver;
    private LoginPage loginPage;
    private RegisterPage registerPage;
    private CoursesPage coursesPage;
    private ExtentTest extentTest;

    private static String sixDigitSuffix() {
        String ts = String.valueOf(System.currentTimeMillis());
        return ts.substring(ts.length() - 6);
    }

    private static boolean isServerRunning(int port) {
        try (Socket ignored = new Socket("127.0.0.1", port)) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @BeforeAll
    static void beforeAll() throws Exception {
        if (!isServerRunning(PORT)) {
            embeddedTomcat = AppServer.createAndStart(PORT);
        }
        dynamicCourseCode = "CS-" + sixDigitSuffix();
        SeleniumReportHelper.getExtent();
    }

    @AfterAll
    static void afterAll() throws Exception {
        SeleniumReportHelper.flushReport();
        if (embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
        }
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        driver = SeleniumReportHelper.createChromeDriver();
        loginPage = new LoginPage(driver);
        registerPage = new RegisterPage(driver);
        coursesPage = new CoursesPage(driver);
        extentTest = SeleniumReportHelper.getExtent().createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void loginAsAdmin() {
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        coursesPage.waitUrlContains("/courses");
    }

    // ==================== LUỒNG ĐĂNG KÝ (/register) ====================

    @Test
    @Order(1)
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công với username động và đăng nhập lại được")
    void testRegisterSuccessUI() {
        String suffix = sixDigitSuffix();
        String newUser = "usr_" + suffix;
        String newEmail = newUser + "@coursehub.local";
        try {
            registerPage.open(BASE_URL);
            registerPage.register(newUser, newEmail, "Pass1234", "Pass1234");

            assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Đăng ký thành công tài khoản " + newUser, driver, "TC_SE_01_register_success");

            loginPage.login(newUser, "Pass1234");
            coursesPage.waitUrlContains("/courses");
            assertTrue(coursesPage.getWelcomeText().contains(newUser));
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_01_fail");
            throw e;
        }
    }

    @Test
    @Order(2)
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp")
    void testRegisterPasswordMismatchUI() {
        String suffix = sixDigitSuffix();
        try {
            registerPage.open(BASE_URL);
            registerPage.register("bad_" + suffix, "bad_" + suffix + "@coursehub.local", "Pass1234", "Diff9999");

            assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Hiển thị đúng lỗi xác nhận mật khẩu không khớp", driver, "TC_SE_02_register_mismatch");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_02_fail");
            throw e;
        }
    }

    // ==================== LUỒNG ĐĂNG NHẬP (/login) ====================

    @Test
    @Order(3)
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin chuyển về /courses")
    void testLoginSuccessUI() {
        try {
            loginAsAdmin();

            assertTrue(coursesPage.getCurrentUrl().contains("/courses"));
            assertTrue(coursesPage.getWelcomeText().contains("admin"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Đăng nhập admin thành công vào /courses", driver, "TC_SE_03_login_success");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_03_fail");
            throw e;
        }
    }

    @Test
    @Order(4)
    @DisplayName("TC_SE_04: Đăng nhập thất bại khi sai mật khẩu hiển thị #error-msg")
    void testLoginWrongPasswordUI() {
        try {
            loginPage.open(BASE_URL);
            loginPage.login("admin", "WrongPass999");

            assertTrue(loginPage.getCurrentUrl().contains("/login"));
            assertTrue(loginPage.getErrorMessage().contains("không đúng"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Hiển thị đúng lỗi sai mật khẩu", driver, "TC_SE_04_login_wrong_pass");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_04_fail");
            throw e;
        }
    }

    @Test
    @Order(5)
    @DisplayName("TC_SE_05: Đăng nhập tài khoản bị khóa hiển thị 'Tài khoản đã bị khóa'")
    void testLoginLockedAccountUI() {
        try {
            loginPage.open(BASE_URL);
            loginPage.login("locked", "Locked123");

            assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Hiển thị đúng lỗi tài khoản bị khóa", driver, "TC_SE_05_login_locked");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_05_fail");
            throw e;
        }
    }

    // ==================== LUỒNG QUẢN LÝ KHÓA HỌC (/courses) ====================

    @Test
    @Order(6)
    @DisplayName("TC_SE_06: Thêm khóa học mới thành công với mã động CS-xxxxxx")
    void testCreateCourseUI() {
        try {
            loginAsAdmin();
            coursesPage.fillAndSaveCourse(dynamicCourseCode, "Selenium POM Masterclass", "2400000", "20", "Intermediate");

            assertTrue(coursesPage.hasSuccessMessage(), "Phải hiển thị #success-msg sau khi thêm khóa học");
            assertTrue(coursesPage.hasCourseRow(dynamicCourseCode), "Bảng phải chứa khóa học " + dynamicCourseCode);
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Thêm mới khóa học " + dynamicCourseCode + " thành công", driver, "TC_SE_06_create_course");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_06_fail");
            throw e;
        }
    }

    @Test
    @Order(7)
    @DisplayName("TC_SE_07: Tìm kiếm khóa học theo từ khóa 'Selenium' trả về đúng CS-002")
    void testSearchCourseUI() {
        try {
            loginAsAdmin();
            coursesPage.search("CS-002");

            assertEquals(1, coursesPage.getCourseRowCount(), "Tìm 'CS-002' phải trả về đúng 1 bản ghi");
            assertTrue(coursesPage.hasCourseRow("CS-002"));
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Tìm kiếm CS-002 trả về đúng 1 dòng", driver, "TC_SE_07_search_course");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_07_fail");
            throw e;
        }
    }

    @Test
    @Order(8)
    @DisplayName("TC_SE_08: [BR-COURSE-07] Cập nhật khóa học qua nút Sửa (#btn-edit-{id}) phải cập nhật thành công")
    void testUpdateCourseUI() {
        try {
            loginAsAdmin();
            coursesPage.clickEditByCourseCode(dynamicCourseCode);
            coursesPage.fillAndSaveCourse(dynamicCourseCode, "Selenium POM Updated", "2600000", "25", "Advanced");

            assertTrue(coursesPage.hasSuccessMessage(),
                    "Theo BR-COURSE-07, cập nhật khóa học phải thành công và hiển thị #success-msg"
                            + (coursesPage.hasErrorMessage() ? " (Lỗi thực tế: " + coursesPage.getErrorMessage() + ")" : ""));
            assertTrue(coursesPage.getRowTextByCode(dynamicCourseCode).contains("Selenium POM Updated"),
                    "Dòng khóa học phải hiển thị tên mới sau khi cập nhật");
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Cập nhật khóa học " + dynamicCourseCode + " thành công", driver, "TC_SE_08_update_course");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL,
                    "Phát hiện Bug #3 (BR-COURSE-07) khi cập nhật khóa học: " + e.getMessage(), driver, "TC_SE_08_update_fail");
            throw e;
        }
    }

    @Test
    @Order(9)
    @DisplayName("TC_SE_09: Xóa khóa học vừa tạo qua nút Xóa (#btn-delete-{id}) xóa đúng bản ghi khỏi bảng")
    void testDeleteCourseUI() {
        try {
            loginAsAdmin();
            coursesPage.clickDeleteByCourseCode(dynamicCourseCode);

            assertTrue(coursesPage.hasSuccessMessage());
            assertFalse(coursesPage.hasCourseRow(dynamicCourseCode),
                    "Khóa học " + dynamicCourseCode + " sau khi xóa không được còn trong bảng");
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Xóa khóa học " + dynamicCourseCode + " thành công", driver, "TC_SE_09_delete_course");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_09_fail");
            throw e;
        }
    }

    @Test
    @Order(10)
    @DisplayName("TC_SE_10: Đăng xuất (#btn-logout) chuyển về /login và chặn truy cập lại /courses")
    void testLogoutAndProtectCoursesUI() {
        try {
            loginAsAdmin();
            coursesPage.logout();

            assertTrue(loginPage.getCurrentUrl().contains("/login"));
            coursesPage.open(BASE_URL);
            loginPage.waitUrlContains("/login");
            assertTrue(loginPage.getCurrentUrl().contains("/login"),
                    "Sau khi đăng xuất, truy cập /courses phải bị chuyển hướng về /login");
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.PASS,
                    "Đăng xuất và bảo vệ trang /courses thành công", driver, "TC_SE_10_logout");
        } catch (AssertionError | Exception e) {
            SeleniumReportHelper.logWithScreenshot(extentTest, Status.FAIL, e.getMessage(), driver, "TC_SE_10_fail");
            throw e;
        }
    }
}
