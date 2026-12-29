package com.restaurant.management.service;

import com.restaurant.management.domain.AuditEvent;
import com.restaurant.management.domain.StaffMember;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.AuditEventRepository;
import com.restaurant.management.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StaffService {

	private final StaffMemberRepository staff;
	private final AuditEventRepository audit;
	private final DutyService duties;

	public StaffService(StaffMemberRepository staff, AuditEventRepository audit, DutyService duties) {
		this.staff = staff;
		this.audit = audit;
		this.duties = duties;
	}

	public List<StaffMember> list(String filter) {
		return staff.findAllByOrderByNameAsc().stream()
			.filter(member -> matches(member, filter))
			.toList();
	}

	public List<StaffMember> employedOn(LocalDate day) {
		return staff.findAllByOrderByNameAsc().stream()
			.filter(member -> member.employedOn(day))
			.toList();
	}

	public StaffMember require(Long id) {
		return staff.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff not found"));
	}

	@Transactional
	public StaffMember create(
		String name,
		String department,
		String designation,
		String phone,
		DayOfWeek weeklyOff,
		Long dutyTypeId,
		BigDecimal dailyHours,
		BigDecimal salary,
		LocalDate joinedOn,
		boolean staysOnPremises,
		boolean aadhaarSubmitted,
		LocalDate leftOn,
		UserAccount actor
	) {
		validate(dailyHours, salary, joinedOn, leftOn);
		duties.require(dutyTypeId);
		List<StaffMember> others = staff.findAllByOrderByNameAsc();
		String knownDepartment = knownDepartment(others, department.trim());
		StaffMember saved = staff.save(new StaffMember(
			name.trim(),
			knownDepartment,
			knownDesignation(others, knownDepartment, designation.trim()),
			phone.trim(),
			weeklyOff,
			dutyTypeId,
			dailyHours,
			salary,
			joinedOn,
			staysOnPremises,
			aadhaarSubmitted,
			leftOn
		));
		audit.save(new AuditEvent(actor, "STAFF_SAVED", "staff", String.valueOf(saved.getId()), saved.getName()));
		return saved;
	}

	@Transactional
	public StaffMember update(
		Long id,
		String name,
		String department,
		String designation,
		String phone,
		DayOfWeek weeklyOff,
		Long dutyTypeId,
		BigDecimal dailyHours,
		BigDecimal salary,
		LocalDate joinedOn,
		boolean staysOnPremises,
		boolean aadhaarSubmitted,
		LocalDate leftOn,
		UserAccount actor
	) {
		validate(dailyHours, salary, joinedOn, leftOn);
		duties.require(dutyTypeId);
		StaffMember member = require(id);
		List<StaffMember> others = staff.findAllByOrderByNameAsc().stream()
			.filter(other -> !other.getId().equals(id))
			.toList();
		String knownDepartment = knownDepartment(others, department.trim());
		member.update(name.trim(), knownDepartment, knownDesignation(others, knownDepartment, designation.trim()), phone.trim(), weeklyOff, dutyTypeId, dailyHours, salary, joinedOn, staysOnPremises, aadhaarSubmitted, leftOn);
		audit.save(new AuditEvent(actor, "STAFF_SAVED", "staff", String.valueOf(id), member.getName()));
		return member;
	}

	@Transactional
	public void delete(Long id, UserAccount actor) {
		StaffMember member = require(id);
		staff.delete(member);
		audit.save(new AuditEvent(actor, "STAFF_REMOVED", "staff", String.valueOf(id), member.getName()));
	}

	private static String knownDepartment(List<StaffMember> others, String department) {
		return others.stream()
			.map(StaffMember::getDepartment)
			.filter(department::equalsIgnoreCase)
			.findFirst()
			.orElse(department);
	}

	private static String knownDesignation(List<StaffMember> others, String department, String designation) {
		return others.stream()
			.filter(other -> department.equalsIgnoreCase(other.getDepartment()))
			.map(StaffMember::getDesignation)
			.filter(designation::equalsIgnoreCase)
			.findFirst()
			.orElse(designation);
	}

	private static boolean matches(StaffMember member, String filter) {
		if ("all".equals(filter)) {
			return true;
		}
		boolean left = member.getLeftOn() != null;
		if ("left".equals(filter)) {
			return left;
		}
		return !left;
	}

	private static void validate(BigDecimal dailyHours, BigDecimal salary, LocalDate joinedOn, LocalDate leftOn) {
		if (dailyHours == null || dailyHours.signum() <= 0 || dailyHours.compareTo(new BigDecimal("24")) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the working hours");
		}
		if (salary == null || salary.signum() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary cannot be negative");
		}
		if (leftOn != null && leftOn.isBefore(joinedOn)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The leaving date cannot be before the joining date");
		}
	}
}
