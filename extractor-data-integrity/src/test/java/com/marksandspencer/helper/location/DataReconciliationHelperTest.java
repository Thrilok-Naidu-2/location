package com.marksandspencer.helper.location;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DataReconciliationHelperTest {

    public static final String DATE_TIME_STRING_1 = "11.11.2011 11:11:11";

    public static final String TIMESTAMP = "2011-11-11T11:11:11Z";

    public static final String FLOORED_TIMESTAMP = "2011-11-11T00:00:00Z";

    public static final String CEILED_TIMESTAMP = "2011-11-11T23:59:59Z";

    public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";


    @Test
    public void testGetInstantForDateTimeIfDateTimeIsCorrectValue() {
        assertEquals(TIMESTAMP, DataReconciliationHelper.getInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN).toString());
    }

    @Test
    public void testGetRoundedInstantForDateTimeIfDateTimeIsCorrectValue() {
        assertAll("Test Ceiling & Flooring for Time Component of DateTime Instant",
                () -> assertEquals(FLOORED_TIMESTAMP, DataReconciliationHelper.getRoundedInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN, LocalTime.MIN).toString(), "Flooring Failed"),
                () -> assertEquals(CEILED_TIMESTAMP, DataReconciliationHelper.getRoundedInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN, LocalTime.MAX).toString(), "Ceiling Failed")
        );

    }

    @Test
    public void testGetInstantForDateTimeIThrowExceptionForWrongDate() {
        assertThrows(DateTimeParseException.class,
                () -> assertEquals(TIMESTAMP, DataReconciliationHelper
                        .getInstantForDateTime("11.11.2011 11.11:11",
                                DATETIME_PATTERN).toString()));
    }

    @Test
    public void testGetLongForStringCorrectValue() {
        assertEquals(1458L, DataReconciliationHelper.getLongForString("1458"));
    }

    @Test
    public void testGetLongForStringEmptyValue() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(""));
    }

    @Test
    public void testGetLongForString() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(null));
    }
}
