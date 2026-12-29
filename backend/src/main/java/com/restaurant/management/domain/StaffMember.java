package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "staff")
public class StaffMember {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column
	private String department;

	@Column(nullable = false)
	private String designation;

	@Column(nullable = false)
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(name = "weekly_off", nullable = false)
	private DayOfWeek weeklyOff;

	@Column(name = "duty_type_id")
	private Long dutyTypeId;

	@Column(name = "daily_hours", nullable = false)
	private BigDecimal dailyHours;

	@Column(nullable = false)
	private BigDecimal salary;

	@Column(name = "joined_on", nullable = false)
	private LocalDate joinedOn;

	@Column(name = "stays_on_premises", nullable = false)
	private boolean staysOnPremises;

	@Column(name = "aadhaar_submitted", nullable = false)
	private boolean aadhaarSubmitted;

	@Column(name = "left_on")
	private LocalDate leftOn;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected StaffMember() {
	}

	public StaffMember(
		String name,
		String department,
		String designation,
		String phone,
		DayOfWeek weeklyOff,
		Long dutyTypeId,
		BigDecimal dailyHours,
		BigDecimal salary,
		LocalDate joinedOn,
		boolean staysOnPremises,
		boolean aadhaarSubmitted,
		LocalDate leftOn
	) {
		update(name, department, designation, phone, weeklyOff, dutyTypeId, dailyHours, salary, joinedOn, staysOnPremises, aadhaarSubmitted, leftOn);
	}

	public void update(
		String name,
		String department,
		String designation,
		String phone,
		DayOfWeek weeklyOff,
		Long dutyTypeId,
		BigDecimal dailyHours,
		BigDecimal salary,
		LocalDate joinedOn,
		boolean staysOnPremises,
		boolean aadhaarSubmitted,
		LocalDate leftOn
	) {
		this.name = name;
		this.department = department;
		this.designation = designation;
		this.phone = phone;
		this.weeklyOff = weeklyOff;
		this.dutyTypeId = dutyTypeId;
		this.dailyHours = dailyHours;
		this.salary = salary;
		this.joinedOn = joinedOn;
		this.staysOnPremises = staysOnPremises;
		this.aadhaarSubmitted = aadhaarSubmitted;
		this.leftOn = leftOn;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDepartment() {
		return department;
	}

	public String getDesignation() {
		return designation;
	}

	public String getPhone() {
		return phone;
	}

	public DayOfWeek getWeeklyOff() {
		return weeklyOff;
	}

	public Long getDutyTypeId() {
		return dutyTypeId;
	}

	public BigDecimal getDailyHours() {
		return dailyHours;
	}

	public BigDecimal getSalary() {
		return salary;
	}

	public LocalDate getJoinedOn() {
		return joinedOn;
	}

	public boolean isStaysOnPremises() {
		return staysOnPremises;
	}

	public boolean isAadhaarSubmitted() {
		return aadhaarSubmitted;
	}

	public LocalDate getLeftOn() {
		return leftOn;
	}

	public boolean employedOn(LocalDate day) {
		return !joinedOn.isAfter(day) && (leftOn == null || !leftOn.isBefore(day));
	}
}
