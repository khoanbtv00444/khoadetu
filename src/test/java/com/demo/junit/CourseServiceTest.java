package com.demo.junit;

import com.demo.model.Course;
import com.demo.repository.DataStore;
import com.demo.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test JUnit 5 cho CourseService (TC_JU_06 -> TC_JU_10) theo BR-COURSE-02..08.
 */
@DisplayName("JUnit 5 - CourseService Unit Tests")
public class CourseServiceTest {

    private CourseService courseService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        courseService = new CourseService();
    }

    @Test
    @DisplayName("TC_JU_06: Thêm khóa học mới hợp lệ (chuẩn hóa mã chữ hoa, biên slots=0, tuition=50_000_000)")
    void testCreateCourseSuccessAndBoundaries() {
        Course created = courseService.create("  cs-006  ", "Playwright Java E2E", 50_000_000.0, 0, "Intermediate");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("CS-006", created.getCode());
        assertEquals("Playwright Java E2E", created.getName());
        assertEquals(50_000_000.0, created.getTuition());
        assertEquals(0, created.getSlots());
        assertEquals(6, courseService.findAll().size());
    }

    @ParameterizedTest
    @DisplayName("TC_JU_07: Thêm khóa học thất bại khi vi phạm ràng buộc mã, tên, học phí, số chỗ hoặc trình độ")
    @CsvSource(value = {
            "'CS-001', 'Trùng mã', 1500000, 10, 'Beginner'",
            "'AB', 'Mã quá ngắn', 1500000, 10, 'Beginner'",
            "'CS_INVALID!', 'Mã sai ký tự', 1500000, 10, 'Beginner'",
            "'CS-009', 'A', 1500000, 10, 'Beginner'",
            "'CS-009', 'Học phí bằng 0', 0, 10, 'Beginner'",
            "'CS-009', 'Học phí vượt 50 triệu', 50000001, 10, 'Beginner'",
            "'CS-009', 'Số chỗ âm', 1500000, -1, 'Beginner'",
            "'CS-009', 'Số chỗ vượt 200', 1500000, 201, 'Beginner'",
            "'CS-009', 'Trình độ rỗng', 1500000, 10, '   '",
            "null, 'Mã null', 1500000, 10, 'Beginner'"
    }, nullValues = "null")
    void testCreateCourseInvalidThrowsIllegalArgument(String code, String name, double tuition, int slots, String level) {
        assertThrows(IllegalArgumentException.class,
                () -> courseService.create(code, name, tuition, slots, level));
    }

    @Test
    @DisplayName("TC_JU_08: Cập nhật khóa học thành công và báo lỗi khi ID không tồn tại hoặc trùng mã khóa học khác")
    void testUpdateCourseSuccessAndErrors() {
        Course updated = courseService.update(1, "cs-001", "Java 21 & Spring Boot 3", 2_800_000, 35, "Advanced");
        assertEquals(1, updated.getId());
        assertEquals("CS-001", updated.getCode());
        assertEquals("Java 21 & Spring Boot 3", updated.getName());
        assertEquals(2_800_000, updated.getTuition());

        assertThrows(IllegalArgumentException.class,
                () -> courseService.update(999, "CS-999", "Unknown Course", 1_000_000, 10, "Beginner"));

        assertThrows(IllegalArgumentException.class,
                () -> courseService.update(1, "CS-002", "Trùng mã CS-002", 1_000_000, 10, "Beginner"));
    }

    @Test
    @DisplayName("TC_JU_09: Xóa khóa học tồn tại thành công và ném lỗi khi xóa ID không tồn tại")
    void testDeleteCourseSuccessAndNotFound() {
        courseService.delete(5);
        assertNull(courseService.findById(5));
        assertEquals(4, courseService.findAll().size());

        assertThrows(IllegalArgumentException.class, () -> courseService.delete(999));
    }

    @Test
    @DisplayName("TC_JU_10: Tìm kiếm khóa học theo từ khóa rỗng, mã, tên và trình độ (không phân biệt hoa/thường)")
    void testSearchCourses() {
        assertEquals(5, courseService.search(null).size());
        assertEquals(5, courseService.search("   ").size());

        List<Course> byCode = courseService.search("cs-004");
        assertEquals(1, byCode.size());
        assertEquals("CS-004", byCode.get(0).getCode());

        List<Course> byName = courseService.search("selenium");
        assertEquals(1, byName.size());
        assertEquals("CS-002", byName.get(0).getCode());

        List<Course> byLevel = courseService.search("beginner");
        assertEquals(2, byLevel.size());
    }
}
