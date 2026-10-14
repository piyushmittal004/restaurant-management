package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "bills")
public class VendorBill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "vendor_id")
	private Vendor vendor;

	@Column(name = "uploaded_on", nullable = false)
	private LocalDate uploadedOn;

	@Column(nullable = false)
	private String shape;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private UploadStatus status = UploadStatus.UPLOADED;

	@ManyToOne
	@JoinColumn(name = "uploaded_by")
	private UserAccount uploadedBy;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected VendorBill() {
	}

	public VendorBill(Vendor vendor, LocalDate uploadedOn, String shape, UserAccount uploadedBy) {
		this.vendor = vendor;
		this.uploadedOn = uploadedOn;
		this.shape = shape;
		this.uploadedBy = uploadedBy;
	}

	public Long getId() {
		return id;
	}

	public Vendor getVendor() {
		return vendor;
	}

	public LocalDate getUploadedOn() {
		return uploadedOn;
	}

	public String getShape() {
		return shape;
	}

	public UploadStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
