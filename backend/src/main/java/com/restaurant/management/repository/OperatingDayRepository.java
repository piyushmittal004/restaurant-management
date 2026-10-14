package com.restaurant.management.repository;

import com.restaurant.management.domain.OperatingDay;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperatingDayRepository extends JpaRepository<OperatingDay, LocalDate> {
}
