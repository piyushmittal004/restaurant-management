package com.restaurant.management.repository;

import com.restaurant.management.domain.AttendanceMark;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<AttendanceMark, Long> {

	List<AttendanceMark> findByBusinessDateBetweenOrderByBusinessDateAsc(LocalDate from, LocalDate to);

	Optional<AttendanceMark> findByStaffIdAndBusinessDate(Long staffId, LocalDate businessDate);
}
