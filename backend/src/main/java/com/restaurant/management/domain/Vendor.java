package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vendors")
public class Vendor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Destination destination;

	@Column(nullable = false)
	private boolean active = true;

	protected Vendor() {
	}

	public Vendor(String name, String phone, Destination destination) {
		this.name = name;
		this.phone = phone;
		this.destination = destination;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getPhone() {
		return phone;
	}

	public Destination getDestination() {
		return destination;
	}

	public boolean isActive() {
		return active;
	}

	public void update(String name, String phone, Destination destination, boolean active) {
		this.name = name;
		this.phone = phone;
		this.destination = destination;
		this.active = active;
	}
}
