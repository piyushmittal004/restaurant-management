package com.restaurant.management.service;

import com.restaurant.management.domain.AttendanceStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SalaryRules {

	private static final BigDecimal HALF = new BigDecimal("0.5");

	private SalaryRules() {
	}

	public record Day(LocalDate date, AttendanceStatus status, BigDecimal overtimeHours) {
	}

	public record Pay(
		int present,
		int weeklyOff,
		int paidWeeklyOff,
		int halfDay,
		int absent,
		int leave,
		BigDecimal overtimeHours,
		BigDecimal paidDays,
		BigDecimal dailyRate,
		BigDecimal hourlyRate,
		BigDecimal basePay,
		BigDecimal overtimePay,
		BigDecimal totalPay
	) {
	}

	/**
	 * {@code days} may include the parts of the first and last week that fall outside {@code month},
	 * so one week is paid only one weekly off across two months.
	 */
	public static Pay calculate(YearMonth month, BigDecimal salary, BigDecimal dailyHours, DayOfWeek dedicated, List<Day> days) {
		Map<LocalDate, LocalDate> paidOffs = paidWeeklyOffs(dedicated, days);
		int present = 0;
		int weeklyOff = 0;
		int paidWeeklyOff = 0;
		int halfDay = 0;
		int absent = 0;
		int leave = 0;
		BigDecimal overtime = BigDecimal.ZERO;
		for (Day day : days) {
			if (!YearMonth.from(day.date()).equals(month)) {
				continue;
			}
			switch (day.status()) {
				case PRESENT -> present++;
				case HALF_DAY -> halfDay++;
				case ABSENT -> absent++;
				case LEAVE -> leave++;
				case WEEKLY_OFF -> {
					weeklyOff++;
					if (day.date().equals(paidOffs.get(WeeklyOffRules.weekStart(day.date())))) {
						paidWeeklyOff++;
					}
				}
			}
			if (day.overtimeHours() != null) {
				overtime = overtime.add(day.overtimeHours());
			}
		}
		BigDecimal paidDays = BigDecimal.valueOf(present + paidWeeklyOff).add(HALF.multiply(BigDecimal.valueOf(halfDay)));
		BigDecimal monthDays = BigDecimal.valueOf(month.lengthOfMonth());
		BigDecimal dailyRate = salary.divide(monthDays, 2, RoundingMode.HALF_UP);
		BigDecimal hourlyRate = salary.divide(monthDays.multiply(dailyHours), 2, RoundingMode.HALF_UP);
		BigDecimal basePay = salary.multiply(paidDays).divide(monthDays, 2, RoundingMode.HALF_UP);
		BigDecimal overtimePay = salary.multiply(overtime).divide(monthDays.multiply(dailyHours), 2, RoundingMode.HALF_UP);
		return new Pay(present, weeklyOff, paidWeeklyOff, halfDay, absent, leave, overtime, paidDays,
			dailyRate, hourlyRate, basePay, overtimePay, basePay.add(overtimePay));
	}

	static Map<LocalDate, LocalDate> paidWeeklyOffs(DayOfWeek dedicated, List<Day> days) {
		Map<LocalDate, LocalDate> paid = new HashMap<>();
		for (Day day : days) {
			if (day.status() != AttendanceStatus.WEEKLY_OFF) {
				continue;
			}
			paid.merge(WeeklyOffRules.weekStart(day.date()), day.date(), (current, next) -> {
				if (current.getDayOfWeek() == dedicated) {
					return current;
				}
				if (next.getDayOfWeek() == dedicated || next.isBefore(current)) {
					return next;
				}
				return current;
			});
		}
		return paid;
	}
}
