package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalTime;

@Entity
@Table(name = "app_settings")
public class AppSetting {

	@Id
	private Integer id;

	@Column(nullable = false)
	private String timezone;

	@Column(name = "po_cutoff")
	private LocalTime poCutoff;

	@Column(name = "bill_cutoff")
	private LocalTime billCutoff;

	protected AppSetting() {
	}

	public Integer getId() {
		return id;
	}

	public String getTimezone() {
		return timezone;
	}

	public LocalTime getPoCutoff() {
		return poCutoff;
	}

	public LocalTime getBillCutoff() {
		return billCutoff;
	}

	public void updateCutoffs(LocalTime poCutoff, LocalTime billCutoff) {
		this.poCutoff = poCutoff;
		this.billCutoff = billCutoff;
	}
}
