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
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "attendance")
public class AttendanceMark {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "staff_id")
	private StaffMember staff;

	@Column(name = "business_date", nullable = false)
	private LocalDate businessDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AttendanceStatus status;

	@Column(name = "overtime_hours")
	private BigDecimal overtimeHours;

	@ManyToOne
	@JoinColumn(name = "recorded_by")
	private UserAccount recordedBy;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();

	protected AttendanceMark() {
	}

	public AttendanceMark(StaffMember staff, LocalDate businessDate, AttendanceStatus status, BigDecimal overtimeHours, UserAccount recordedBy) {
		this.staff = staff;
		this.businessDate = businessDate;
		revise(status, overtimeHours, recordedBy);
	}

	public void revise(AttendanceStatus status, BigDecimal overtimeHours, UserAccount recordedBy) {
		this.status = status;
		this.overtimeHours = overtimeHours;
		this.recordedBy = recordedBy;
		this.updatedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public StaffMember getStaff() {
		return staff;
	}

	public LocalDate getBusinessDate() {
		return businessDate;
	}

	public AttendanceStatus getStatus() {
		return status;
	}

	public BigDecimal getOvertimeHours() {
		return overtimeHours;
	}
}
