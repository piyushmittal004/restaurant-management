package com.restaurant.management.domain;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public enum AttendanceStatus {
	PRESENT("P"),
	ABSENT("A"),
	WEEKLY_OFF("W"),
	HALF_DAY("H"),
	LEAVE("L");

	private final String code;

	AttendanceStatus(String code) {
		this.code = code;
	}

	public String code() {
		return code;
	}

	public static AttendanceStatus fromCode(String code) {
		for (AttendanceStatus status : values()) {
			if (status.code.equals(code)) {
				return status;
			}
		}
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose present, absent, weekly off, half day, or leave");
	}
}
