package com.restaurant.management.service;

import com.restaurant.management.domain.DutySlot;
import java.time.LocalTime;
import java.util.List;

public final class DutyRules {

	private static final int DAY = 24 * 60;

	private DutyRules() {
	}

	/** Periods must follow one another with a break between them and fit inside 24 hours. */
	public static boolean valid(List<DutySlot> slots) {
		if (slots == null || slots.isEmpty()) {
			return false;
		}
		int first = minutes(slots.getFirst().getStartsAt());
		int previousEnd = -1;
		for (DutySlot slot : slots) {
			int start = minutes(slot.getStartsAt());
			int length = Math.floorMod(minutes(slot.getEndsAt()) - start, DAY);
			if (length == 0) {
				return false;
			}
			int offset = Math.floorMod(start - first, DAY);
			if (previousEnd >= 0 && offset <= previousEnd) {
				return false;
			}
			previousEnd = offset + length;
			if (previousEnd > DAY) {
				return false;
			}
		}
		return true;
	}

	private static int minutes(LocalTime time) {
		return time.getHour() * 60 + time.getMinute();
	}
}
