package com.restaurant.management.repository;

import com.restaurant.management.domain.StaffMember;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffMemberRepository extends JpaRepository<StaffMember, Long> {

	List<StaffMember> findAllByOrderByNameAsc();
}
