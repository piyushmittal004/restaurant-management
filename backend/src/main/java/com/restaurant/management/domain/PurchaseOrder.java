package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.FetchType;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "business_date", nullable = false)
	private LocalDate businessDate;

	@ManyToOne(optional = false, fetch = FetchType.EAGER)
	@JoinColumn(name = "vendor_id")
	private Vendor vendor;

	@ManyToOne(optional = false, fetch = FetchType.EAGER)
	@JoinColumn(name = "section_id")
	private FormSection section;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private UploadStatus status = UploadStatus.UPLOADED;

	@Column(name = "ai_text")
	private String aiText;

	@Column(name = "order_text")
	private String orderText;

	@Column(name = "read_error")
	private String readError;

	@ManyToOne
	@JoinColumn(name = "uploaded_by")
	private UserAccount uploadedBy;

	@ManyToOne
	@JoinColumn(name = "confirmed_by")
	private UserAccount confirmedBy;

	@Column(name = "confirmed_at")
	private Instant confirmedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected PurchaseOrder() {
	}

	public PurchaseOrder(LocalDate businessDate, Vendor vendor, UserAccount uploadedBy) {
		this.businessDate = businessDate;
		this.vendor = vendor;
		this.section = vendor.getSection();
		this.uploadedBy = uploadedBy;
	}

	public void read(String text) {
		this.aiText = text;
		this.readError = null;
	}

	public void readFailed(String error) {
		this.readError = error;
	}

	public void confirm(String text, UserAccount actor) {
		this.orderText = text;
		this.status = UploadStatus.CONFIRMED;
		this.confirmedBy = actor;
		this.confirmedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public LocalDate getBusinessDate() {
		return businessDate;
	}

	public Vendor getVendor() {
		return vendor;
	}

	public FormSection getSection() {
		return section;
	}

	public UploadStatus getStatus() {
		return status;
	}

	public String getAiText() {
		return aiText;
	}

	public String getOrderText() {
		return orderText;
	}

	public String getReadError() {
		return readError;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
