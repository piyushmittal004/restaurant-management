package com.restaurant.management.repository;

import com.restaurant.management.domain.DutyType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DutyTypeRepository extends JpaRepository<DutyType, Long> {

	List<DutyType> findAllByOrderByIdAsc();

	boolean existsByNameIgnoreCase(String name);
}
