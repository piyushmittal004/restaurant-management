package com.restaurant.management.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public final class WeeklyOffRules {

	private WeeklyOffRules() {
	}

	public static LocalDate weekStart(LocalDate date) {
		return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	public static String tone(DayOfWeek dedicated, LocalDate day, boolean weeklyOff, long weeklyOffsInWeek) {
		if (!weeklyOff) {
			return "NONE";
		}
		if (day.getDayOfWeek() != dedicated || weeklyOffsInWeek > 1) {
			return "INVALID";
		}
		return "VALID";
	}
}
