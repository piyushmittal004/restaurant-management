package com.restaurant.management.repository;

import com.restaurant.management.domain.CatalogItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CatalogItemRepository extends JpaRepository<CatalogItem, Long> {

	@Query("""
		select item from CatalogItem item
		join fetch item.section
		where item.active = true
		order by item.section.sortOrder, item.sortOrder
		""")
	List<CatalogItem> findActiveWithSection();
}
