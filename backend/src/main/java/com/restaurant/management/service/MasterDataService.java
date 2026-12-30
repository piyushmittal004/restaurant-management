package com.restaurant.management.service;

import com.restaurant.management.domain.Destination;
import com.restaurant.management.domain.FormSection;
import com.restaurant.management.domain.Vendor;
import com.restaurant.management.domain.VendorSection;
import com.restaurant.management.repository.FormSectionRepository;
import com.restaurant.management.repository.VendorRepository;
import com.restaurant.management.repository.VendorSectionRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MasterDataService {

	private final VendorRepository vendors;
	private final FormSectionRepository sections;
	private final VendorSectionRepository vendorSections;

	public MasterDataService(VendorRepository vendors, FormSectionRepository sections, VendorSectionRepository vendorSections) {
		this.vendors = vendors;
		this.sections = sections;
		this.vendorSections = vendorSections;
	}

	public List<Vendor> vendors() {
		return vendors.findAllByOrderByNameAsc();
	}

	public List<FormSection> sections() {
		return sections.findAllByOrderBySortOrderAsc();
	}

	public List<VendorSection> links() {
		return vendorSections.findAll();
	}

	@Transactional
	public FormSection createSection(String name) {
		String trimmed = name.trim();
		requireUniqueName(trimmed, null);
		return sections.save(new FormSection(trimmed, sections.maxSortOrder() + 1));
	}

	@Transactional
	public FormSection renameSection(Long id, String name) {
		FormSection section = sections.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
		String trimmed = name.trim();
		requireUniqueName(trimmed, id);
		section.rename(trimmed);
		return section;
	}

	private void requireUniqueName(String name, Long exceptId) {
		boolean taken = sections.findAllByOrderBySortOrderAsc().stream()
			.anyMatch(section -> !section.getId().equals(exceptId) && section.getName().equalsIgnoreCase(name));
		if (taken) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That section already exists");
		}
	}

	@Transactional
	public Vendor createVendor(String name, String phone, Destination destination, Long sectionId) {
		String normalizedPhone = blankToNull(phone);
		requirePhoneForChat(destination, normalizedPhone);
		return vendors.save(new Vendor(name.trim(), normalizedPhone, destination, requireSection(sectionId)));
	}

	@Transactional
	public Vendor updateVendor(Long id, String name, String phone, Destination destination, Long sectionId, boolean active) {
		Vendor vendor = vendors.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		String normalizedPhone = blankToNull(phone);
		requirePhoneForChat(destination, normalizedPhone);
		vendor.update(name.trim(), normalizedPhone, destination, requireSection(sectionId), active);
		return vendor;
	}

	@Transactional
	public void assignSection(Long sectionId, Long vendorId) {
		FormSection section = sections.findById(sectionId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
		VendorSection link = vendorSections.findBySectionId(sectionId).orElse(null);
		if (vendorId == null) {
			if (link != null) {
				vendorSections.delete(link);
			}
			return;
		}
		Vendor vendor = vendors.findById(vendorId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		if (link == null) {
			vendorSections.save(new VendorSection(vendor, section));
		} else {
			link.assign(vendor);
		}
	}

	private FormSection requireSection(Long sectionId) {
		if (sectionId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a section");
		}
		return sections.findById(sectionId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
	}

	private static void requirePhoneForChat(Destination destination, String phone) {
		if (destination == Destination.CHAT && phone == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A direct WhatsApp chat needs a mobile number");
		}
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
