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
@Table(name = "purchase_orders")
public class PurchaseOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "business_date", nullable = false, unique = true)
	private LocalDate businessDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private UploadStatus status = UploadStatus.UPLOADED;

	@ManyToOne
	@JoinColumn(name = "uploaded_by")
	private UserAccount uploadedBy;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected PurchaseOrder() {
	}

	public PurchaseOrder(LocalDate businessDate, UserAccount uploadedBy) {
		this.businessDate = businessDate;
		this.uploadedBy = uploadedBy;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getBusinessDate() {
		return businessDate;
	}

	public UploadStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
