package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.restaurant.management.domain.AttendanceStatus;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class MonthlyReportRulesTest {

	private static SalaryRules.Day day(int month, int date, AttendanceStatus status) {
		return new SalaryRules.Day(LocalDate.of(2026, month, date), status, null);
	}

	@Test
	void paysPresentHalfDaysOneWeeklyOffAndOvertime() {
		List<SalaryRules.Day> days = List.of(
			new SalaryRules.Day(LocalDate.of(2026, 11, 2), AttendanceStatus.PRESENT, new BigDecimal("5")),
			day(11, 3, AttendanceStatus.WEEKLY_OFF),
			day(11, 4, AttendanceStatus.WEEKLY_OFF),
			day(11, 5, AttendanceStatus.HALF_DAY),
			day(11, 6, AttendanceStatus.ABSENT),
			day(11, 7, AttendanceStatus.LEAVE)
		);
		SalaryRules.Pay pay = SalaryRules.calculate(YearMonth.of(2026, 11), new BigDecimal("30000"), BigDecimal.TEN, DayOfWeek.WEDNESDAY, days);
		assertEquals(2, pay.weeklyOff());
		assertEquals(1, pay.paidWeeklyOff());
		assertEquals(new BigDecimal("2.5"), pay.paidDays());
		assertEquals(new BigDecimal("2500.00"), pay.basePay());
		assertEquals(new BigDecimal("500.00"), pay.overtimePay());
		assertEquals(new BigDecimal("3000.00"), pay.totalPay());
	}

	@Test
	void aWeekAcrossTwoMonthsPaysOneWeeklyOff() {
		List<SalaryRules.Day> days = List.of(day(11, 30, AttendanceStatus.WEEKLY_OFF), day(12, 2, AttendanceStatus.WEEKLY_OFF));
		SalaryRules.Pay december = SalaryRules.calculate(YearMonth.of(2026, 12), new BigDecimal("31000"), BigDecimal.TEN, DayOfWeek.FRIDAY, days);
		assertEquals(1, december.weeklyOff());
		assertEquals(0, december.paidWeeklyOff());
		SalaryRules.Pay november = SalaryRules.calculate(YearMonth.of(2026, 11), new BigDecimal("31000"), BigDecimal.TEN, DayOfWeek.FRIDAY, days);
		assertEquals(1, november.paidWeeklyOff());
	}

	@Test
	void classifiesAnomalies() {
		LocalDate monday = LocalDate.of(2026, 11, 2);
		LocalDate tuesday = monday.plusDays(1);
		assertEquals(AnomalyRules.Kind.WORKED_ON_WEEKLY_OFF, AnomalyRules.kind(DayOfWeek.MONDAY, monday, AttendanceStatus.PRESENT));
		assertEquals(AnomalyRules.Kind.WORKED_ON_WEEKLY_OFF, AnomalyRules.kind(DayOfWeek.MONDAY, monday, AttendanceStatus.HALF_DAY));
		assertNull(AnomalyRules.kind(DayOfWeek.MONDAY, monday, AttendanceStatus.WEEKLY_OFF));
		assertNull(AnomalyRules.kind(DayOfWeek.MONDAY, tuesday, AttendanceStatus.PRESENT));
		assertEquals(AnomalyRules.Kind.WRONG_WEEKLY_OFF, AnomalyRules.kind(DayOfWeek.MONDAY, tuesday, AttendanceStatus.WEEKLY_OFF));
		assertEquals(AnomalyRules.Kind.HALF_DAY, AnomalyRules.kind(DayOfWeek.MONDAY, tuesday, AttendanceStatus.HALF_DAY));
		assertEquals(AnomalyRules.Kind.ABSENT, AnomalyRules.kind(DayOfWeek.MONDAY, tuesday, AttendanceStatus.ABSENT));
		assertEquals(AnomalyRules.Kind.LEAVE, AnomalyRules.kind(DayOfWeek.MONDAY, tuesday, AttendanceStatus.LEAVE));
	}
}
