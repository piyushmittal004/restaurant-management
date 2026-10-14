package com.restaurant.management.controller;

import com.restaurant.management.domain.Destination;
import com.restaurant.management.domain.Vendor;
import com.restaurant.management.domain.VendorSection;
import com.restaurant.management.service.MasterDataService;
import com.restaurant.management.service.RateService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

	private final MasterDataService masterData;
	private final RateService rates;

	public CatalogController(MasterDataService masterData, RateService rates) {
		this.masterData = masterData;
		this.rates = rates;
	}

	@GetMapping("/vendors")
	public List<VendorResponse> vendors() {
		return masterData.vendors().stream().map(VendorResponse::from).toList();
	}

	@PostMapping("/vendors")
	@PreAuthorize("hasRole('ADMIN')")
	public VendorResponse createVendor(@Valid @RequestBody VendorRequest request) {
		return VendorResponse.from(masterData.createVendor(request.name(), request.phone(), request.destination()));
	}

	@PatchMapping("/vendors/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public VendorResponse updateVendor(@PathVariable Long id, @Valid @RequestBody VendorUpdate request) {
		return VendorResponse.from(masterData.updateVendor(id, request.name(), request.phone(), request.destination(), request.active()));
	}

	@GetMapping("/sections")
	public List<SectionResponse> sections() {
		var links = masterData.links();
		return masterData.sections().stream().map(section -> {
			VendorSection link = links.stream().filter(item -> item.getSection().getId().equals(section.getId())).findFirst().orElse(null);
			Long vendorId = link == null ? null : link.getVendor().getId();
			String vendorName = link == null ? null : link.getVendor().getName();
			return new SectionResponse(section.getId(), section.getCode(), section.getName(), vendorId, vendorName);
		}).toList();
	}

	@PutMapping("/sections/{id}/vendor")
	@PreAuthorize("hasRole('ADMIN')")
	public void assignSection(@PathVariable Long id, @RequestBody SectionAssignment request) {
		masterData.assignSection(id, request.vendorId());
	}

	@GetMapping("/items")
	public List<ItemResponse> items() {
		return rates.items().stream()
			.map(item -> new ItemResponse(item.getId(), item.getName(), item.getUnit(), item.getSection().getName()))
			.toList();
	}

	public record VendorRequest(
		@NotBlank(message = "Vendor name is required") String name,
		String phone,
		@NotNull(message = "Choose a WhatsApp destination") Destination destination
	) {
	}

	public record VendorUpdate(
		@NotBlank(message = "Vendor name is required") String name,
		String phone,
		@NotNull Destination destination,
		boolean active
	) {
	}

	public record VendorResponse(Long id, String name, String phone, Destination destination, boolean active) {
		static VendorResponse from(Vendor vendor) {
			return new VendorResponse(vendor.getId(), vendor.getName(), vendor.getPhone(), vendor.getDestination(), vendor.isActive());
		}
	}

	public record SectionResponse(Long id, String code, String name, Long vendorId, String vendorName) {
	}

	public record SectionAssignment(Long vendorId) {
	}

	public record ItemResponse(Long id, String name, String unit, String sectionName) {
	}
}
