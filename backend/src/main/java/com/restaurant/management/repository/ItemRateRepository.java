package com.restaurant.management.repository;

import com.restaurant.management.domain.ItemRate;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ItemRateRepository extends JpaRepository<ItemRate, Long> {

	@Query("""
		select rate from ItemRate rate
		join fetch rate.item
		where rate.vendor.id = :vendorId
		""")
	List<ItemRate> findByVendorId(Long vendorId);

	Optional<ItemRate> findByItemIdAndVendorIdAndEffectiveOn(Long itemId, Long vendorId, LocalDate effectiveOn);
}
