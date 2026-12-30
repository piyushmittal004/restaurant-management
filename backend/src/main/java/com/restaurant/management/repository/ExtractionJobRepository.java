package com.restaurant.management.repository;

import com.restaurant.management.domain.ExtractionJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtractionJobRepository extends JpaRepository<ExtractionJob, Long> {

	void deleteByImageId(Long imageId);
}
