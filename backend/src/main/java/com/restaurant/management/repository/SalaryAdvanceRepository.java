package com.restaurant.management.repository;

import com.restaurant.management.domain.SalaryAdvance;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaryAdvanceRepository extends JpaRepository<SalaryAdvance, Long> {

	List<SalaryAdvance> findByGivenOnBetweenOrderByGivenOnAscIdAsc(LocalDate from, LocalDate to);
}
