package com.restaurant.management.service;

import com.restaurant.management.domain.AttendanceStatus;
import java.time.DayOfWeek;
import java.time.LocalDate;

public final class AnomalyRules {

	private AnomalyRules() {
	}

	public enum Kind {
		WORKED_ON_WEEKLY_OFF,
		WRONG_WEEKLY_OFF,
		HALF_DAY,
		ABSENT,
		LEAVE
	}

	public static Kind kind(DayOfWeek dedicated, LocalDate day, AttendanceStatus status) {
		boolean onWeeklyOff = day.getDayOfWeek() == dedicated;
		return switch (status) {
			case PRESENT -> onWeeklyOff ? Kind.WORKED_ON_WEEKLY_OFF : null;
			case HALF_DAY -> onWeeklyOff ? Kind.WORKED_ON_WEEKLY_OFF : Kind.HALF_DAY;
			case WEEKLY_OFF -> onWeeklyOff ? null : Kind.WRONG_WEEKLY_OFF;
			case ABSENT -> Kind.ABSENT;
			case LEAVE -> Kind.LEAVE;
		};
	}
}
