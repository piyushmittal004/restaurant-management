package com.restaurant.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OrderTextTest {

	@Test
	void keepsOneItemPerLine() {
		assertEquals(
			"Malai Paneer — 6 kg\nAmul Cream — 3 kg",
			OrderText.clean("  Malai Paneer — 6 kg \n\nAmul Cream — 3 kg\n")
		);
	}

	@Test
	void stripsCodeFencesFromAReading() {
		assertEquals("Curd — 25 kg", PurchaseOrderReader.clean("```\nCurd — 25 kg\n```"));
	}
}
