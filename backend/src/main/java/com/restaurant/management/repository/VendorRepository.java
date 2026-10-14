package com.restaurant.management.repository;

import com.restaurant.management.domain.Vendor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

	List<Vendor> findAllByOrderByNameAsc();
}
