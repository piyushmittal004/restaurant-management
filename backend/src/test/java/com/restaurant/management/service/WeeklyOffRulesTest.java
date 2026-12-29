package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class WeeklyOffRulesTest {

	@Test
	void weekStartsOnMonday() {
		assertEquals(LocalDate.of(2026, 10, 12), WeeklyOffRules.weekStart(LocalDate.of(2026, 10, 13)));
		assertEquals(LocalDate.of(2026, 10, 12), WeeklyOffRules.weekStart(LocalDate.of(2026, 10, 18)));
	}

	@Test
	void dedicatedWeeklyOffIsBlue() {
		LocalDate monday = LocalDate.of(2026, 10, 12);
		assertEquals("VALID", WeeklyOffRules.tone(DayOfWeek.MONDAY, monday, true, 1));
	}

	@Test
	void weeklyOffOnAnotherDayIsRed() {
		assertEquals("INVALID", WeeklyOffRules.tone(DayOfWeek.MONDAY, LocalDate.of(2026, 10, 14), true, 1));
	}

	@Test
	void aSecondWeeklyOffInTheSameWeekIsRed() {
		LocalDate monday = LocalDate.of(2026, 10, 12);
		assertEquals("INVALID", WeeklyOffRules.tone(DayOfWeek.MONDAY, monday, true, 2));
	}

	@Test
	void otherAttendanceIsNotColoredAsAWeeklyOff() {
		assertEquals("NONE", WeeklyOffRules.tone(DayOfWeek.MONDAY, LocalDate.of(2026, 10, 13), false, 0));
	}

	@Test
	void attendanceStaysOpenThroughThatCalendarDay() {
		LocalDate day = LocalDate.of(2026, 10, 13);
		assertEquals(true, DayWindowRules.attendanceOpen(LocalDateTime.of(2026, 10, 13, 23, 30), day));
		assertEquals(false, DayWindowRules.attendanceOpen(LocalDateTime.of(2026, 10, 14, 0, 0), day));
	}

	@Test
	void onlyAnAdminCanMarkAPastDay() {
		LocalDate day = LocalDate.of(2026, 10, 13);
		LocalDate next = day.plusDays(1);
		assertEquals(true, DayWindowRules.attendanceOpenFor(day, day, false));
		assertEquals(false, DayWindowRules.attendanceOpenFor(next, day, false));
		assertEquals(true, DayWindowRules.attendanceOpenFor(next, day, true));
		assertEquals(false, DayWindowRules.attendanceOpenFor(day, next, true));
		assertEquals(false, DayWindowRules.attendanceOpenFor(day, next, false));
	}
}
