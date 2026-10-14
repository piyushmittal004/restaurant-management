package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "operating_days")
public class OperatingDay {

	@Id
	@Column(name = "business_date")
	private LocalDate businessDate;

	@Column(name = "po_reopened_until")
	private LocalDateTime poReopenedUntil;

	@ManyToOne
	@JoinColumn(name = "po_reopened_by")
	private UserAccount poReopenedBy;

	@Column(name = "bill_reopened_until")
	private LocalDateTime billReopenedUntil;

	@ManyToOne
	@JoinColumn(name = "bill_reopened_by")
	private UserAccount billReopenedBy;

	@Column(name = "attendance_reopened_until")
	private LocalDateTime attendanceReopenedUntil;

	@ManyToOne
	@JoinColumn(name = "attendance_reopened_by")
	private UserAccount attendanceReopenedBy;

	protected OperatingDay() {
	}

	public OperatingDay(LocalDate businessDate) {
		this.businessDate = businessDate;
	}

	public LocalDate getBusinessDate() {
		return businessDate;
	}

	public LocalDateTime getPoReopenedUntil() {
		return poReopenedUntil;
	}

	public LocalDateTime getBillReopenedUntil() {
		return billReopenedUntil;
	}

	public LocalDateTime getAttendanceReopenedUntil() {
		return attendanceReopenedUntil;
	}

	public void reopenPurchaseOrder(LocalDateTime until, UserAccount admin) {
		this.poReopenedUntil = until;
		this.poReopenedBy = admin;
	}

	public void reopenBills(LocalDateTime until, UserAccount admin) {
		this.billReopenedUntil = until;
		this.billReopenedBy = admin;
	}

	public void reopenAttendance(LocalDateTime until, UserAccount admin) {
		this.attendanceReopenedUntil = until;
		this.attendanceReopenedBy = admin;
	}
}
