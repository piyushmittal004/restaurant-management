package com.restaurant.management.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "vendor_sections")
public class VendorSection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "vendor_id")
	private Vendor vendor;

	@ManyToOne(optional = false)
	@JoinColumn(name = "section_id", unique = true)
	private FormSection section;

	protected VendorSection() {
	}

	public VendorSection(Vendor vendor, FormSection section) {
		this.vendor = vendor;
		this.section = section;
	}

	public Long getId() {
		return id;
	}

	public Vendor getVendor() {
		return vendor;
	}

	public FormSection getSection() {
		return section;
	}

	public void assign(Vendor vendor) {
		this.vendor = vendor;
	}
}
