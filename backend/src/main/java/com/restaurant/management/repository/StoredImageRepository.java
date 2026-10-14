package com.restaurant.management.repository;

import com.restaurant.management.domain.StoredImage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredImageRepository extends JpaRepository<StoredImage, Long> {

	Optional<StoredImage> findFirstByPurchaseOrderIdOrderByIdAsc(Long purchaseOrderId);

	Optional<StoredImage> findFirstByBillIdOrderByIdAsc(Long billId);

	Optional<StoredImage> findFirstByExpenseSheetIdOrderByIdAsc(Long expenseSheetId);
}
