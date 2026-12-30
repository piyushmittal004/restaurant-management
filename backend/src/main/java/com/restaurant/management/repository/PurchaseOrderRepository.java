package com.restaurant.management.repository;

import com.restaurant.management.domain.PurchaseOrder;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

	List<PurchaseOrder> findByBusinessDateOrderByIdAsc(LocalDate businessDate);

	long countByBusinessDate(LocalDate businessDate);

	boolean existsByBusinessDateAndVendorId(LocalDate businessDate, Long vendorId);
}
