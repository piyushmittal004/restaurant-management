package com.restaurant.management.repository;

import com.restaurant.management.domain.PurchaseOrder;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

	Optional<PurchaseOrder> findByBusinessDate(LocalDate businessDate);

	boolean existsByBusinessDate(LocalDate businessDate);
}
