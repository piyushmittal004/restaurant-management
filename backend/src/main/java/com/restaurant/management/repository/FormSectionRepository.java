package com.restaurant.management.repository;

import com.restaurant.management.domain.FormSection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormSectionRepository extends JpaRepository<FormSection, Long> {

	List<FormSection> findAllByOrderBySortOrderAsc();
}
