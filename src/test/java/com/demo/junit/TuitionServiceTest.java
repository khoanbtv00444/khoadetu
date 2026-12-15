package com.demo.junit;

import com.demo.service.TuitionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test JUnit 5 cho TuitionService (TC_JU_11 -> TC_JU_15) theo BR-TUITION-01..04.
 */
@DisplayName("JUnit 5 - TuitionService Unit Tests")
public class TuitionServiceTest {

    private TuitionService tuitionService;

    @BeforeEach
    void setUp() {
        tuitionService = new TuitionService();
    }

    @ParameterizedTest
    @DisplayName("TC_JU_11: Đầu vào không hợp lệ (baseTuition <= 0, students < 1, scholarshipCode lạ) ném IllegalArgumentException")
    @CsvSource(value = {
            "0, 1, null",
            "-500000, 2, null",
            "1000000, 0, null",
            "1000000, -3, null",
            "1000000, 2, 'INVALID_CODE'"
    }, nullValues = "null")
    void testCalculateTuitionInvalidInputs(double baseTuition, int students, String scholarshipCode) {
        assertThrows(IllegalArgumentException.class,
                () -> tuitionService.calculateTuition(baseTuition, students, scholarshipCode));
    }

    @ParameterizedTest
    @DisplayName("TC_JU_12: Kiểm tra giá trị biên giảm giá số lượng học viên (BR-TUITION-02: 1-2: 0%, 3-5: 10%, >=6: 15%)")
    @CsvSource({
            "1000000, 1, 1000000",
            "1000000, 2, 2000000",
            "1000000, 3, 2700000",
            "1000000, 5, 4500000",
            "1000000, 6, 5100000",
            "1000000, 10, 8500000"
    })
    void testBulkDiscountBoundaries(double baseTuition, int students, long expectedTotal) {
        assertEquals(expectedTotal, tuitionService.calculateTuition(baseTuition, students, null));
    }

    @Test
    @DisplayName("TC_JU_13: Kiểm tra mã ALUMNI10 (dưới ngưỡng < 1.000.000, đạt ngưỡng và chạm trần 300.000)")
    void testAlumni10ThresholdAndCap() {
        // afterBulk = 900_000 (< 1_000_000) -> không giảm thêm
        assertEquals(900_000L, tuitionService.calculateTuition(900_000, 1, "ALUMNI10"));

        // afterBulk = 1_000_000 -> giảm 10% = 100_000 -> 900_000
        assertEquals(900_000L, tuitionService.calculateTuition(1_000_000, 1, "  alumni10  "));

        // afterBulk = 4_000_000 (2_000_000 * 2, 0% bulk) -> 10% = 400_000 nhưng trần 300_000 -> 3_700_000
        assertEquals(3_700_000L, tuitionService.calculateTuition(2_000_000, 2, "ALUMNI10"));
    }

    @Test
    @DisplayName("TC_JU_14: Kiểm tra mã EARLY20 hợp lệ (afterBulk >= 2.000.000) và chạm trần giảm tối đa 800.000")
    void testEarly20ValidAndCap() {
        // afterBulk = 2_000_000 (1_000_000 * 2, 0% bulk) -> giảm 20% = 400_000 -> 1_600_000
        assertEquals(1_600_000L, tuitionService.calculateTuition(1_000_000, 2, "early20"));

        // afterBulk = 5_000_000 (2_500_000 * 2, 0% bulk) -> 20% = 1_000_000 nhưng trần 800_000 -> 4_200_000
        assertEquals(4_200_000L, tuitionService.calculateTuition(2_500_000, 2, "EARLY20"));
    }

    @Test
    @DisplayName("TC_JU_15: [BR-TUITION-03] EARLY20 không được áp dụng khi subtotal >= 2.000.000 nhưng afterBulk < 2.000.000")
    void testEarly20NotAppliedWhenAfterBulkBelowThreshold() {
        // subtotal = 700_000 * 3 = 2_100_000; giảm 10% bulk -> afterBulk = 1_890_000 (< 2_000_000)
        // Theo BR-TUITION-03, điều kiện áp dụng EARLY20 là afterBulk >= 2_000_000 -> không giảm thêm -> 1_890_000
        long actual = tuitionService.calculateTuition(700_000, 3, "EARLY20");
        assertEquals(1_890_000L, actual,
                "Theo BR-TUITION-03, afterBulk = 1_890_000 < 2_000_000 nên không được áp dụng mã EARLY20");
    }
}
