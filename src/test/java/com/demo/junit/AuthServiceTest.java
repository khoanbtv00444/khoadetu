package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test JUnit 5 cho AuthService (TC_JU_01 -> TC_JU_05) theo BR-AUTH-01..04.
 */
@DisplayName("JUnit 5 - AuthService Unit Tests")
public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản hợp lệ (không phân biệt hoa/thường username)")
    void testLoginSuccess() {
        User admin = authService.login("admin", "Admin123");
        assertNotNull(admin);
        assertEquals("ADMIN", admin.getRole());
        assertTrue(admin.isActive());

        User staffTrim = authService.login("  STAFF  ", "Staff123");
        assertNotNull(staffTrim);
        assertEquals("staff", staffTrim.getUsername());
        assertEquals("USER", staffTrim.getRole());
    }

    @ParameterizedTest
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu, không tồn tại hoặc input rỗng/null")
    @CsvSource(value = {
            "'admin', 'WrongPass1'",
            "'admin', 'admin123'",
            "'unknown_user', 'Admin123'",
            "'', 'Admin123'",
            "'   ', 'Admin123'",
            "'admin', ''",
            "null, 'Admin123'",
            "'admin', null"
    }, nullValues = "null")
    void testLoginInvalidReturnsNull(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccountThrowsException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @DisplayName("TC_JU_04: Kiểm tra giá trị biên chính sách mật khẩu (BR-AUTH-03)")
    @CsvSource(value = {
            "'abc12', false",
            "'abc123', true",
            "'Abcdefghijklmnopqrstuvwxyz123456', true",
            "'Abcdefghijklmnopqrstuvwxyz1234567', false",
            "'abc 123', false",
            "'abcdef', false",
            "'123456', false",
            "null, false"
    }, nullValues = "null")
    void testIsValidPasswordBoundaries(String password, boolean expectedValid) {
        assertEquals(expectedValid, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản hợp lệ thành công và chặn vi phạm ràng buộc (trùng/sai định dạng/lệch confirm)")
    void testRegisterSuccessAndValidationErrors() {
        User created = authService.register("  new_student01  ", "  new01@coursehub.local ", "Pass1234", "Pass1234");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_student01", created.getUsername());
        assertEquals("new01@coursehub.local", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        // Vi phạm trùng username (không phân biệt hoa/thường), trùng email, sai format, lệch confirm
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "other@coursehub.local", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validUser", "ADMIN@coursehub.local", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ab", "ok@coursehub.local", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validUser", "bad-email", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("validUser", "ok@coursehub.local", "Pass123", "Pass999"));
    }
}
