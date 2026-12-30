package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class DayWindowRulesTest {

	private final LocalDate day = LocalDate.of(2026, 10, 12);

	@Test
	void staysOpenUntilTheCutoff() {
		assertTrue(DayWindowRules.isOpen(day.atTime(22, 59), day, LocalTime.of(23, 0), null));
		assertTrue(DayWindowRules.isOpen(day.atTime(23, 0), day, LocalTime.of(23, 0), null));
	}

	@Test
	void closesAfterTheCutoffUntilAnAdminReopensIt() {
		assertFalse(DayWindowRules.isOpen(day.atTime(23, 1), day, LocalTime.of(23, 0), null));
		assertTrue(DayWindowRules.isOpen(day.atTime(23, 30), day, LocalTime.of(23, 0), day.atTime(23, 45)));
		assertFalse(DayWindowRules.isOpen(day.atTime(23, 45), day, LocalTime.of(23, 0), day.atTime(23, 45)));
	}

	@Test
	void staysOpenWhenNoCutoffHasBeenSet() {
		assertTrue(DayWindowRules.isOpen(LocalDateTime.of(2026, 10, 12, 23, 59), day, null, null));
	}

	@Test
	void purchaseOrdersStayOpenUntilMidnight() {
		assertTrue(DayWindowRules.purchaseOrderOpen(day.atTime(23, 59), day, null));
		assertFalse(DayWindowRules.purchaseOrderOpen(day.plusDays(1).atStartOfDay(), day, null));
		assertTrue(DayWindowRules.purchaseOrderOpen(day.plusDays(1).atTime(9, 0), day, day.plusDays(1).atTime(10, 0)));
		assertFalse(DayWindowRules.purchaseOrderOpen(day.minusDays(1).atTime(12, 0), day, null));
	}
}
