package com.restaurant.management.repository;

import com.restaurant.management.domain.FormSection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FormSectionRepository extends JpaRepository<FormSection, Long> {

	List<FormSection> findAllByOrderBySortOrderAsc();

	@Query("select coalesce(max(section.sortOrder), 0) from FormSection section")
	int maxSortOrder();

	boolean existsByNameIgnoreCase(String name);
}
