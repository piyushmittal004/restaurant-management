package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "images")
public class StoredImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "purchase_order_id")
	private PurchaseOrder purchaseOrder;

	@ManyToOne
	@JoinColumn(name = "bill_id")
	private VendorBill bill;

	@ManyToOne
	@JoinColumn(name = "expense_sheet_id")
	private ExpenseSheet expenseSheet;

	@Column(name = "storage_key", nullable = false)
	private String storageKey;

	@Column(name = "content_type")
	private String contentType;

	@ManyToOne
	@JoinColumn(name = "uploaded_by")
	private UserAccount uploadedBy;

	@Column(name = "uploaded_at", nullable = false)
	private Instant uploadedAt = Instant.now();

	protected StoredImage() {
	}

	public StoredImage(PurchaseOrder purchaseOrder, VendorBill bill, ExpenseSheet expenseSheet, String storageKey, String contentType, UserAccount uploadedBy) {
		this.purchaseOrder = purchaseOrder;
		this.bill = bill;
		this.expenseSheet = expenseSheet;
		this.storageKey = storageKey;
		this.contentType = contentType;
		this.uploadedBy = uploadedBy;
	}

	public Long getId() {
		return id;
	}

	public String getStorageKey() {
		return storageKey;
	}

	public String getContentType() {
		return contentType;
	}
}
