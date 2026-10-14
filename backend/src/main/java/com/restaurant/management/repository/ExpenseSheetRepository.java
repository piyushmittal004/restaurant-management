package com.restaurant.management.repository;

import com.restaurant.management.domain.ExpenseSheet;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseSheetRepository extends JpaRepository<ExpenseSheet, Long> {

	Optional<ExpenseSheet> findByBusinessDate(LocalDate businessDate);

	boolean existsByBusinessDate(LocalDate businessDate);
}
