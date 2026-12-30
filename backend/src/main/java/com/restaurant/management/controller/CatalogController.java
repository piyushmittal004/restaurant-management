package com.restaurant.management.controller;

import com.restaurant.management.domain.Destination;
import com.restaurant.management.domain.FormSection;
import com.restaurant.management.domain.Vendor;
import com.restaurant.management.service.MasterDataService;
import com.restaurant.management.service.RateService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
		return VendorResponse.from(masterData.createVendor(request.name(), request.phone(), request.destination(), request.sectionId()));
	}

	@PatchMapping("/vendors/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public VendorResponse updateVendor(@PathVariable Long id, @Valid @RequestBody VendorUpdate request) {
		return VendorResponse.from(masterData.updateVendor(
			id,
			request.name(),
			request.phone(),
			request.destination(),
			request.sectionId(),
			request.active()
		));
	}

	@GetMapping("/sections")
	public List<SectionResponse> sections() {
		List<Vendor> vendors = masterData.vendors();
		return masterData.sections().stream().map(section -> new SectionResponse(
			section.getId(),
			section.getCode(),
			section.getName(),
			vendors.stream()
				.filter(vendor -> vendor.getSection() != null && vendor.getSection().getId().equals(section.getId()))
				.map(vendor -> new SectionVendor(vendor.getId(), vendor.getName(), vendor.isActive()))
				.toList()
		)).toList();
	}

	@PostMapping("/sections")
	@PreAuthorize("hasRole('ADMIN')")
	public SectionResponse createSection(@Valid @RequestBody SectionRequest request) {
		FormSection section = masterData.createSection(request.name());
		return new SectionResponse(section.getId(), section.getCode(), section.getName(), List.of());
	}

	@PatchMapping("/sections/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public SectionResponse renameSection(@PathVariable Long id, @Valid @RequestBody SectionRequest request) {
		FormSection section = masterData.renameSection(id, request.name());
		return sections().stream().filter(item -> item.id().equals(section.getId())).findFirst()
			.orElse(new SectionResponse(section.getId(), section.getCode(), section.getName(), List.of()));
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
		@NotNull(message = "Choose a WhatsApp destination") Destination destination,
		@NotNull(message = "Choose a section") Long sectionId
	) {
	}

	public record VendorUpdate(
		@NotBlank(message = "Vendor name is required") String name,
		String phone,
		@NotNull Destination destination,
		@NotNull(message = "Choose a section") Long sectionId,
		boolean active
	) {
	}

	public record VendorResponse(
		Long id,
		String name,
		String phone,
		Destination destination,
		Long sectionId,
		String sectionName,
		boolean active
	) {
		static VendorResponse from(Vendor vendor) {
			FormSection section = vendor.getSection();
			return new VendorResponse(
				vendor.getId(),
				vendor.getName(),
				vendor.getPhone(),
				vendor.getDestination(),
				section == null ? null : section.getId(),
				section == null ? null : section.getName(),
				vendor.isActive()
			);
		}
	}

	public record SectionRequest(
		@NotBlank(message = "Section name is required")
		@Size(max = 120, message = "Section name is too long")
		String name
	) {
	}

	public record SectionResponse(Long id, String code, String name, List<SectionVendor> vendors) {
	}

	public record SectionVendor(Long id, String name, boolean active) {
	}

	public record SectionAssignment(Long vendorId) {
	}

	public record ItemResponse(Long id, String name, String unit, String sectionName) {
	}
}
