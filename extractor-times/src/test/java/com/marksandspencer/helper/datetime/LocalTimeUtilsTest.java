package com.marksandspencer.helper.datetime;

import org.junit.Test;

import java.time.LocalTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class LocalTimeUtilsTest {

	@Test
	public void parseNonStandardTimeWithSeconds() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime("123456");
		LocalTime expected = LocalTime.of(12, 34, 56);
		assertEquals(expected, parsed);
	}

	@Test
	public void parseNonStandardTimeWithoutSeconds() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime("1234");
		LocalTime expected = LocalTime.of(12, 34);
		assertEquals(expected, parsed);
	}

	@Test
	public void parseStandardTimeWithSeconds() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime("12:34:56");
		LocalTime expected = LocalTime.of(12, 34, 56);
		assertEquals(expected, parsed);
	}

	@Test
	public void parseStandardTimeWithoutSeconds() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime("12:34");
		LocalTime expected = LocalTime.of(12, 34);
		assertEquals(expected, parsed);
	}

	@Test
	public void parseZeroHour() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime("000000");
		LocalTime expected = LocalTime.of(0, 0, 0);
		assertEquals(expected, parsed);
	}

	@Test
	public void parseNullString() {
		LocalTime parsed = LocalTimeUtils.parseLocalTime(null);
		assertNull(parsed);
	}

	@Test(expected = Exception.class)
	public void parseExceptionForEpmtyString() {
		LocalTimeUtils.parseLocalTime("");
	}

	@Test(expected = Exception.class)
	public void parseExceptionForWhitespace() {
		LocalTimeUtils.parseLocalTime(" ");
	}

	@Test(expected = Exception.class)
	public void parseExceptionForOtherString() {
		LocalTimeUtils.parseLocalTime("a1");
	}

}