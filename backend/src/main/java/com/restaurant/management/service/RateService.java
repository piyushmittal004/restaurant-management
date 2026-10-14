package com.restaurant.management.service;

import com.restaurant.management.domain.AuditEvent;
import com.restaurant.management.domain.CatalogItem;
import com.restaurant.management.domain.ItemRate;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.domain.Vendor;
import com.restaurant.management.repository.AuditEventRepository;
import com.restaurant.management.repository.CatalogItemRepository;
import com.restaurant.management.repository.ItemRateRepository;
import com.restaurant.management.repository.VendorRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RateService {

	private final CatalogItemRepository items;
	private final VendorRepository vendors;
	private final ItemRateRepository rates;
	private final AuditEventRepository audit;

	public RateService(
		CatalogItemRepository items,
		VendorRepository vendors,
		ItemRateRepository rates,
		AuditEventRepository audit
	) {
		this.items = items;
		this.vendors = vendors;
		this.rates = rates;
		this.audit = audit;
	}

	public List<CatalogItem> items() {
		return items.findActiveWithSection();
	}

	public List<EffectiveRate> effectiveRates(Long vendorId, LocalDate day) {
		Vendor vendor = vendors.findById(vendorId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		Map<Long, ItemRate> latest = RateRules.latestByItem(rates.findByVendorId(vendor.getId()), day);
		List<EffectiveRate> rows = new ArrayList<>();
		for (CatalogItem item : items.findActiveWithSection()) {
			ItemRate rate = latest.get(item.getId());
			rows.add(new EffectiveRate(
				item.getId(),
				item.getName(),
				item.getSection().getName(),
				item.getUnit(),
				rate == null ? null : rate.getRate(),
				rate == null ? null : rate.getUnit(),
				rate == null ? null : rate.getEffectiveOn()
			));
		}
		return rows;
	}

	@Transactional
	public ItemRate setRate(Long itemId, Long vendorId, BigDecimal rate, String unit, LocalDate effectiveOn, UserAccount admin) {
		if (rate.signum() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rate cannot be negative");
		}
		CatalogItem item = items.findById(itemId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
		Vendor vendor = vendors.findById(vendorId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		ItemRate saved = rates.findByItemIdAndVendorIdAndEffectiveOn(itemId, vendorId, effectiveOn)
			.orElse(null);
		if (saved == null) {
			saved = rates.save(new ItemRate(item, vendor, rate, unit.trim(), effectiveOn, admin));
		} else {
			saved.revise(rate, unit.trim());
		}
		audit.save(new AuditEvent(
			admin,
			"RATE_SET",
			"item_rate",
			String.valueOf(saved.getId()),
			item.getName() + " @ " + rate + " from " + effectiveOn
		));
		return saved;
	}

	public record EffectiveRate(
		Long itemId,
		String itemName,
		String sectionName,
		String catalogUnit,
		BigDecimal rate,
		String rateUnit,
		LocalDate effectiveOn
	) {
	}
}
