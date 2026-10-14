package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "item_rates")
public class ItemRate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "catalog_item_id")
	private CatalogItem item;

	@ManyToOne(optional = false)
	@JoinColumn(name = "vendor_id")
	private Vendor vendor;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rate;

	@Column(nullable = false)
	private String unit;

	@Column(name = "effective_on", nullable = false)
	private LocalDate effectiveOn;

	@ManyToOne(optional = false)
	@JoinColumn(name = "set_by")
	private UserAccount setBy;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected ItemRate() {
	}

	public ItemRate(CatalogItem item, Vendor vendor, BigDecimal rate, String unit, LocalDate effectiveOn, UserAccount setBy) {
		this.item = item;
		this.vendor = vendor;
		this.rate = rate;
		this.unit = unit;
		this.effectiveOn = effectiveOn;
		this.setBy = setBy;
	}

	public Long getId() {
		return id;
	}

	public CatalogItem getItem() {
		return item;
	}

	public Vendor getVendor() {
		return vendor;
	}

	public BigDecimal getRate() {
		return rate;
	}

	public String getUnit() {
		return unit;
	}

	public LocalDate getEffectiveOn() {
		return effectiveOn;
	}

	public void revise(java.math.BigDecimal rate, String unit) {
		this.rate = rate;
		this.unit = unit;
	}
}
