package com.restaurant.management.repository;

import com.restaurant.management.domain.VendorBill;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorBillRepository extends JpaRepository<VendorBill, Long> {

	List<VendorBill> findByUploadedOnOrderByCreatedAtAsc(LocalDate uploadedOn);
}
