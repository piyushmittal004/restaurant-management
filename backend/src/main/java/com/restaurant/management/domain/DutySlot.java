package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalTime;

@Embeddable
public class DutySlot {

	@Column(name = "starts_minute", nullable = false)
	private int startsMinute;

	@Column(name = "ends_minute", nullable = false)
	private int endsMinute;

	protected DutySlot() {
	}

	public DutySlot(LocalTime startsAt, LocalTime endsAt) {
		this.startsMinute = startsAt.getHour() * 60 + startsAt.getMinute();
		this.endsMinute = endsAt.getHour() * 60 + endsAt.getMinute();
	}

	public LocalTime getStartsAt() {
		return LocalTime.of(startsMinute / 60, startsMinute % 60);
	}

	public LocalTime getEndsAt() {
		return LocalTime.of(endsMinute / 60, endsMinute % 60);
	}
}
