package com.restaurant.management.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class DayWindowRules {

	private DayWindowRules() {
	}

	public static boolean isOpen(LocalDateTime now, LocalDate businessDate, LocalTime cutoff, LocalDateTime reopenedUntil) {
		if (cutoff == null) {
			return true;
		}
		if (!now.isAfter(businessDate.atTime(cutoff))) {
			return true;
		}
		return reopenedUntil != null && now.isBefore(reopenedUntil);
	}

	public static boolean attendanceOpen(LocalDateTime now, LocalDate businessDate, LocalDateTime reopenedUntil) {
		if (now.toLocalDate().equals(businessDate)) {
			return true;
		}
		return reopenedUntil != null && now.isBefore(reopenedUntil);
	}
}
