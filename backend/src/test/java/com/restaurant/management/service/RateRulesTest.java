package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.restaurant.management.domain.CatalogItem;
import com.restaurant.management.domain.ItemRate;
import com.restaurant.management.domain.Vendor;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RateRulesTest {

	@Test
	void copiesTheLatestPriceOnOrBeforeTheDay() throws Exception {
		CatalogItem item = new CatalogItem();
		setId(item, 5L);
		Vendor vendor = new Vendor("Dairy", "9999999999", com.restaurant.management.domain.Destination.CHAT, null);
		ItemRate older = new ItemRate(item, vendor, new BigDecimal("59.00"), "kg", LocalDate.of(2026, 10, 1), null);
		ItemRate newer = new ItemRate(item, vendor, new BigDecimal("62.00"), "kg", LocalDate.of(2026, 10, 10), null);
		ItemRate future = new ItemRate(item, vendor, new BigDecimal("70.00"), "kg", LocalDate.of(2026, 10, 20), null);

		var chosen = RateRules.latest(List.of(older, future, newer), LocalDate.of(2026, 10, 12));

		assertTrue(chosen.isPresent());
		assertEquals(new BigDecimal("62.00"), chosen.get().getRate());
	}

	private static void setId(Object target, Long id) throws Exception {
		Field field = target.getClass().getDeclaredField("id");
		field.setAccessible(true);
		field.set(target, id);
	}
}
