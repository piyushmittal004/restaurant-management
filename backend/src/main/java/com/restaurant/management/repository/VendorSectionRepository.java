package com.restaurant.management.repository;

import com.restaurant.management.domain.VendorSection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorSectionRepository extends JpaRepository<VendorSection, Long> {

	Optional<VendorSection> findBySectionId(Long sectionId);
}
