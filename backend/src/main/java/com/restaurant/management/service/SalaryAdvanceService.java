package com.restaurant.management.service;

import com.restaurant.management.domain.AuditEvent;
import com.restaurant.management.domain.SalaryAdvance;
import com.restaurant.management.domain.StaffMember;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.AuditEventRepository;
import com.restaurant.management.repository.SalaryAdvanceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SalaryAdvanceService {

	private static final BigDecimal LIMIT = new BigDecimal("999999999999.99");

	private final SalaryAdvanceRepository advances;
	private final StaffService staff;
	private final WindowService windows;
	private final AuditEventRepository audit;

	public SalaryAdvanceService(SalaryAdvanceRepository advances, StaffService staff, WindowService windows, AuditEventRepository audit) {
		this.advances = advances;
		this.staff = staff;
		this.windows = windows;
		this.audit = audit;
	}

	public List<SalaryAdvance> between(LocalDate from, LocalDate to) {
		return advances.findByGivenOnBetweenOrderByGivenOnAscIdAsc(from, to);
	}

	@Transactional
	public SalaryAdvance add(Long staffId, LocalDate givenOn, BigDecimal amount, String note, UserAccount actor) {
		StaffMember member = staff.require(staffId);
		if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2 || amount.compareTo(LIMIT) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid advance amount");
		}
		if (givenOn.isAfter(windows.today())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An advance cannot be dated in the future");
		}
		if (!member.employedOn(givenOn)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That staff was not working on that day");
		}
		String trimmed = note == null || note.isBlank() ? null : note.trim();
		SalaryAdvance saved = advances.save(new SalaryAdvance(member, givenOn, amount.setScale(2), trimmed, actor));
		audit.save(new AuditEvent(actor, "ADVANCE_ADDED", "salary_advance", String.valueOf(saved.getId()), describe(saved)));
		return saved;
	}

	@Transactional
	public void remove(Long id, UserAccount actor) {
		SalaryAdvance advance = advances.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Advance not found"));
		advances.delete(advance);
		audit.save(new AuditEvent(actor, "ADVANCE_REMOVED", "salary_advance", String.valueOf(id), describe(advance)));
	}

	private static String describe(SalaryAdvance advance) {
		return "staff=" + advance.getStaff().getId() + " on=" + advance.getGivenOn() + " amount=" + advance.getAmount();
	}
}
