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

	public static boolean purchaseOrderOpen(LocalDateTime now, LocalDate businessDate, LocalDateTime reopenedUntil) {
		if (businessDate.isAfter(now.toLocalDate())) {
			return false;
		}
		if (businessDate.equals(now.toLocalDate())) {
			return true;
		}
		return reopenedUntil != null && now.isBefore(reopenedUntil);
	}

	public static boolean attendanceOpen(LocalDateTime now, LocalDate businessDate) {
		return now.toLocalDate().equals(businessDate);
	}

	public static boolean attendanceOpenFor(LocalDate today, LocalDate businessDate, boolean admin) {
		return admin ? !businessDate.isAfter(today) : businessDate.equals(today);
	}
}
