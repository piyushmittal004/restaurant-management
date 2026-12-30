package com.restaurant.management.service;

public final class OrderText {

	private OrderText() {
	}

	public static String clean(String text) {
		if (text == null) {
			return "";
		}
		return text.replace("\r", "").lines()
			.map(String::trim)
			.filter(line -> !line.isEmpty())
			.reduce((a, b) -> a + "\n" + b)
			.orElse("");
	}
}
