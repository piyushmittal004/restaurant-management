package com.restaurant.management.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "duty_types")
public class DutyType {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "duty_slots", joinColumns = @JoinColumn(name = "duty_type_id"))
	@OrderColumn(name = "slot_order")
	private List<DutySlot> slots = new ArrayList<>();

	protected DutyType() {
	}

	public DutyType(String name, List<DutySlot> slots) {
		this.name = name;
		this.slots = new ArrayList<>(slots);
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public List<DutySlot> getSlots() {
		return slots;
	}
}
