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
import java.time.LocalDate;

@Entity
@Table(name = "salary_advances")
public class SalaryAdvance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "staff_id")
	private StaffMember staff;

	@Column(name = "given_on", nullable = false)
	private LocalDate givenOn;

	@Column(nullable = false)
	private BigDecimal amount;

	private String note;

	@ManyToOne
	@JoinColumn(name = "recorded_by")
	private UserAccount recordedBy;

	protected SalaryAdvance() {
	}

	public SalaryAdvance(StaffMember staff, LocalDate givenOn, BigDecimal amount, String note, UserAccount recordedBy) {
		this.staff = staff;
		this.givenOn = givenOn;
		this.amount = amount;
		this.note = note;
		this.recordedBy = recordedBy;
	}

	public Long getId() {
		return id;
	}

	public StaffMember getStaff() {
		return staff;
	}

	public LocalDate getGivenOn() {
		return givenOn;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getNote() {
		return note;
	}
}
