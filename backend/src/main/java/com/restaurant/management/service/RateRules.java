package com.restaurant.management.service;

import com.restaurant.management.domain.ItemRate;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RateRules {

	private RateRules() {
	}

	public static Map<Long, ItemRate> latestByItem(List<ItemRate> rates, LocalDate day) {
		Map<Long, ItemRate> chosen = new HashMap<>();
		for (ItemRate rate : rates) {
			if (rate.getEffectiveOn().isAfter(day)) {
				continue;
			}
			Long itemId = rate.getItem().getId();
			ItemRate current = chosen.get(itemId);
			if (current == null || rate.getEffectiveOn().isAfter(current.getEffectiveOn())) {
				chosen.put(itemId, rate);
			}
		}
		return chosen;
	}

	public static Optional<ItemRate> latest(List<ItemRate> rates, LocalDate day) {
		return rates.stream()
			.filter(rate -> !rate.getEffectiveOn().isAfter(day))
			.max(Comparator.comparing(ItemRate::getEffectiveOn));
	}
}
