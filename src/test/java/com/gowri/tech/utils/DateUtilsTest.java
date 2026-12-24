package com.gowri.tech.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.Test;

class DateUtilsTest {

    // ==============================
    // parseIsoDate()
    // ==============================

    @Test
    void parseIsoDate_ValidDate_ReturnsLocalDate() {
        assertEquals(
                LocalDate.of(2025, 6, 15),
                DateUtils.parseIsoDate("2025-06-15"));
    }

    @Test
    void parseIsoDate_WithSpaces_ReturnsLocalDate() {
        assertEquals(
                LocalDate.of(2025, 6, 15),
                DateUtils.parseIsoDate(" 2025-06-15 "));
    }

    @Test
    void parseIsoDate_LeapYear_ReturnsLocalDate() {
        assertEquals(
                LocalDate.of(2024, 2, 29),
                DateUtils.parseIsoDate("2024-02-29"));
    }

    @Test
    void parseIsoDate_InvalidLeapYear_ThrowsException() {
        assertThrows(
                DateUtils.DateFormatException.class,
                () -> DateUtils.parseIsoDate("2025-02-29"));
    }

    @Test
    void parseIsoDate_InvalidMonth_ThrowsException() {
        assertThrows(
                DateUtils.DateFormatException.class,
                () -> DateUtils.parseIsoDate("2025-13-15"));
    }

    @Test
    void parseIsoDate_InvalidDay_ThrowsException() {
        assertThrows(
                DateUtils.DateFormatException.class,
                () -> DateUtils.parseIsoDate("2025-04-31"));
    }

    @Test
    void parseIsoDate_InvalidFormat_ThrowsException() {
        assertThrows(
                DateUtils.DateFormatException.class,
                () -> DateUtils.parseIsoDate("15-06-2025"));
    }

    @Test
    void parseIsoDate_EmptyString_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DateUtils.parseIsoDate(""));
    }

    @Test
    void parseIsoDate_BlankString_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DateUtils.parseIsoDate("   "));
    }

    @Test
    void parseIsoDate_NullValue_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DateUtils.parseIsoDate(null));
    }

    // ==============================
    // formatDate()
    // ==============================

    @Test
    void formatDate_ValidDate_ReturnsFormattedDate() {
        String result = DateUtils.formatDate(
                LocalDate.of(2025, 6, 15),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"));

        assertEquals("15-06-2025", result);
    }

    @Test
    void formatDate_IsoFormatter_ReturnsIsoDate() {
        String result = DateUtils.formatDate(
                LocalDate.of(2025, 6, 15),
                DateUtils.ISO_LOCAL_DATE_STRICT);

        assertEquals("2025-06-15", result);
    }

    @Test
    void formatDate_NullDate_ThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.formatDate(
                        null, DateTimeFormatter.ISO_LOCAL_DATE));
    }

    @Test
    void formatDate_NullFormatter_ThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.formatDate(
                        LocalDate.now(), null));
    }

    // ==============================
    // toLocalDateTime()
    // ==============================

    @Test
    void toLocalDateTime_Utc_ReturnsExpectedDateTime() {
        Instant instant = Instant.parse("2025-06-15T10:30:00Z");

        LocalDateTime result = DateUtils.toLocalDateTime(
                instant, ZoneOffset.UTC);

        assertEquals(
                LocalDateTime.of(2025, 6, 15, 10, 30),
                result);
    }

    @Test
    void toLocalDateTime_IndianZone_ReturnsExpectedDateTime() {
        Instant instant = Instant.parse("2025-06-15T10:30:00Z");

        LocalDateTime result = DateUtils.toLocalDateTime(
                instant, ZoneId.of("Asia/Kolkata"));

        assertEquals(
                LocalDateTime.of(2025, 6, 15, 16, 0),
                result);
    }

    @Test
    void toLocalDateTime_NullInstant_ThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.toLocalDateTime(
                        null, ZoneOffset.UTC));
    }

    @Test
    void toLocalDateTime_NullZoneId_ThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.toLocalDateTime(
                        Instant.now(), null));
    }

    // ==============================
    // validateDateRange()
    // ==============================

    @Test
    void validateDateRange_ValidRange_DoesNotThrowException() {
        assertDoesNotThrow(
                () -> DateUtils.validateDateRange(
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 12, 31)));
    }

    @Test
    void validateDateRange_SameDates_DoesNotThrowException() {
        LocalDate date = LocalDate.of(2025, 6, 15);

        assertDoesNotThrow(
                () -> DateUtils.validateDateRange(date, date));
    }

    @Test
    void validateDateRange_StartAfterEnd_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DateUtils.validateDateRange(
                        LocalDate.of(2025, 12, 31),
                        LocalDate.of(2025, 1, 1)));

        assertTrue(exception.getMessage().contains("must not be after"));
    }

    @Test
    void validateDateRange_NullStartDate_ThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.validateDateRange(
                        null, LocalDate.of(2025, 12, 31)));
    }

    @Test
    void validateDateRange_NullEndDate_ThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.validateDateRange(
                        LocalDate.of(2025, 1, 1), null));
    }

    // ==============================
    // isBetweenInclusive()
    // ==============================

    @Test
    void isBetweenInclusive_TargetWithinRange_ReturnsTrue() {
        assertTrue(DateUtils.isBetweenInclusive(
                LocalDate.of(2025, 6, 15),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_TargetEqualsStartDate_ReturnsTrue() {
        LocalDate start = LocalDate.of(2025, 1, 1);

        assertTrue(DateUtils.isBetweenInclusive(
                start, start, LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_TargetEqualsEndDate_ReturnsTrue() {
        LocalDate end = LocalDate.of(2025, 12, 31);

        assertTrue(DateUtils.isBetweenInclusive(
                end, LocalDate.of(2025, 1, 1), end));
    }

    @Test
    void isBetweenInclusive_TargetBeforeRange_ReturnsFalse() {
        assertFalse(DateUtils.isBetweenInclusive(
                LocalDate.of(2024, 12, 31),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_TargetAfterRange_ReturnsFalse() {
        assertFalse(DateUtils.isBetweenInclusive(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_InvalidRange_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DateUtils.isBetweenInclusive(
                        LocalDate.of(2025, 6, 15),
                        LocalDate.of(2025, 12, 31),
                        LocalDate.of(2025, 1, 1)));
    }

    @Test
    void isBetweenInclusive_NullTargetDate_ThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.isBetweenInclusive(
                        null,
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_NullStartDate_ThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.isBetweenInclusive(
                        LocalDate.now(),
                        null,
                        LocalDate.of(2025, 12, 31)));
    }

    @Test
    void isBetweenInclusive_NullEndDate_ThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> DateUtils.isBetweenInclusive(
                        LocalDate.now(),
                        LocalDate.of(2025, 1, 1),
                        null));
    }

    // ==============================
    // UTC constant
    // ==============================

    @Test
    void utcConstant_ReturnsUtcZone() {
        assertEquals(ZoneOffset.UTC, DateUtils.UTC);
    }

    // ==============================
    // Utility constructor
    // ==============================

    @Test
    void constructor_ThrowsAssertionError() throws Exception {
        Constructor<DateUtils> constructor =
                DateUtils.class.getDeclaredConstructor();

        constructor.setAccessible(true);

        InvocationTargetException exception = assertThrows(
                InvocationTargetException.class,
                constructor::newInstance);

        assertInstanceOf(
                AssertionError.class,
                exception.getCause());

        assertEquals(
                "DateUtils is a utility class and cannot be instantiated",
                exception.getCause().getMessage());
    }
}
