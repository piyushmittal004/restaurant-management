package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.restaurant.management.domain.DutySlot;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DutyRulesTest {

	private static DutySlot slot(int from, int to) {
		return new DutySlot(LocalTime.of(from, 0), LocalTime.of(to, 0));
	}

	@Test
	void acceptsStraightAndBreakDutiesThatEndAtMidnight() {
		assertTrue(DutyRules.valid(List.of(slot(14, 0))));
		assertTrue(DutyRules.valid(List.of(slot(11, 16), slot(19, 0))));
	}

	@Test
	void rejectsOverlappingOrEmptyPeriods() {
		assertFalse(DutyRules.valid(List.of()));
		assertFalse(DutyRules.valid(List.of(slot(10, 10))));
		assertFalse(DutyRules.valid(List.of(slot(11, 16), slot(15, 20))));
		assertFalse(DutyRules.valid(List.of(slot(11, 16), slot(9, 12))));
	}
}
