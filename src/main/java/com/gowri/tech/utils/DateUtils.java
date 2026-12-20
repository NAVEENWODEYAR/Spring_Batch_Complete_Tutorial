package com.gowri.tech.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for strict ISO date parsing, formatting, zone conversions, and range checks.
 */
public final class DateUtils {

    private static final Logger log = LoggerFactory.getLogger(DateUtils.class);
    public static final ZoneId UTC = ZoneOffset.UTC;

    // Strict resolution prevents silent rollovers such as 2025-02-29 -> 2025-02-28.
    public static final DateTimeFormatter ISO_LOCAL_DATE_STRICT =
            DateTimeFormatter.ISO_LOCAL_DATE.withResolverStyle(ResolverStyle.STRICT);

    private DateUtils() {
        throw new AssertionError("DateUtils is a utility class and cannot be instantiated");
    }

    /**
     * Parses a strict ISO-8601 date string ({@code yyyy-MM-dd}).
     *
     * @param value raw date string to parse
     * @return parsed {@link LocalDate}
     * @throws IllegalArgumentException if {@code value} is null or blank
     * @throws DateFormatException if parsing fails
     */
    public static LocalDate parseIsoDate(String value) {
        requireNonBlank(value, "value");
        String trimmed = value.trim();

        try {
            return LocalDate.parse(trimmed, ISO_LOCAL_DATE_STRICT);
        } catch (DateTimeParseException ex) {
            // Log length rather than raw value to avoid leaking sensitive or noisy payloads.
            log.warn("Failed to parse ISO date input (length={})", trimmed.length(), ex);
            throw new DateFormatException("Invalid ISO date: '" + trimmed + "'", ex);
        }
    }

    /**
     * Formats a {@link LocalDate} using the supplied formatter.
     *
     * @param date date to format
     * @param formatter target formatter
     * @return formatted date string
     * @throws NullPointerException if {@code date} or {@code formatter} is null
     * @throws DateFormatException if formatting fails
     */
    public static String formatDate(LocalDate date, DateTimeFormatter formatter) {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(formatter, "formatter must not be null");

        try {
            return date.format(formatter);
        } catch (RuntimeException ex) {
            log.error("Failed to format LocalDate {}", date, ex);
            throw new DateFormatException("Unable to format date: " + date, ex);
        }
    }

    /**
     * Converts an {@link Instant} to a {@link LocalDateTime} in the given time zone.
     *
     * @param instant UTC timestamp to convert
     * @param zoneId target time zone
     * @return local date-time in {@code zoneId}
     * @throws NullPointerException if {@code instant} or {@code zoneId} is null
     * @throws DateFormatException if zone conversion fails
     */
    public static LocalDateTime toLocalDateTime(Instant instant, ZoneId zoneId) {
        Objects.requireNonNull(instant, "instant must not be null");
        Objects.requireNonNull(zoneId, "zoneId must not be null");

        try {
            return LocalDateTime.ofInstant(instant, zoneId);
        } catch (RuntimeException ex) {
            log.error("Failed to convert instant {} to zone {}", instant, zoneId, ex);
            throw new DateFormatException("Failed zone conversion for zone: " + zoneId, ex);
        }
    }

    /**
     * Ensures {@code startDate} is not after {@code endDate} (inclusive).
     *
     * @param startDate range start
     * @param endDate range end
     * @throws NullPointerException if either date is null
     * @throws IllegalArgumentException if {@code startDate} is after {@code endDate}
     */
    public static void validateDateRange(LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");

        if (startDate.isAfter(endDate)) {
            log.warn("Invalid date range: startDate={} is after endDate={}", startDate, endDate);
            throw new IllegalArgumentException(
                    "startDate (" + startDate + ") must not be after endDate (" + endDate + ")");
        }
    }

    /**
     * Checks whether {@code targetDate} falls within {@code [startDate, endDate]} inclusive.
     *
     * @param targetDate date to test
     * @param startDate range start
     * @param endDate range end
     * @return {@code true} if within bounds, otherwise {@code false}
     * @throws NullPointerException if any date is null
     * @throws IllegalArgumentException if {@code startDate} is after {@code endDate}
     */
    public static boolean isBetweenInclusive(
            LocalDate targetDate, LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(targetDate, "targetDate must not be null");
        validateDateRange(startDate, endDate); // Guard range ordering before comparison.

        return !targetDate.isBefore(startDate) && !targetDate.isAfter(endDate);
    }

    // Shared guard for a single string input before trimming/parsing.
    private static void requireNonBlank(String value, String fieldName) {
        if (StringUtils.isBlank(value)) {
            log.warn("Rejected null or blank date input for field '{}'", fieldName);
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }

    // Guards multiple date strings at once; logs field names without exposing values.
    private static void requireNoneBlank(String fieldNames, String... values) {
        if (StringUtils.isAnyBlank(values)) {
            log.warn("Rejected null or blank date input in fields [{}]", fieldNames);
            throw new IllegalArgumentException("Fields must not be null or blank: " + fieldNames);
        }
    }

    /**
     * Unchecked wrapper for date parsing and formatting failures.
     */
    public static final class DateFormatException extends RuntimeException {
        public DateFormatException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    
}