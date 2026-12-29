package com.restaurant.management.service;

import com.restaurant.management.domain.AuditEvent;
import com.restaurant.management.domain.DutySlot;
import com.restaurant.management.domain.DutyType;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.AuditEventRepository;
import com.restaurant.management.repository.DutyTypeRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DutyService {

	private final DutyTypeRepository duties;
	private final AuditEventRepository audit;

	public DutyService(DutyTypeRepository duties, AuditEventRepository audit) {
		this.duties = duties;
		this.audit = audit;
	}

	public List<DutyType> list() {
		return duties.findAllByOrderByIdAsc();
	}

	public DutyType require(Long id) {
		return duties.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a duty timing"));
	}

	@Transactional
	public DutyType create(String name, List<DutySlot> slots, UserAccount actor) {
		String trimmed = name.trim();
		if (duties.existsByNameIgnoreCase(trimmed)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That duty timing already exists");
		}
		if (!DutyRules.valid(slots)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duty periods must follow one another within 24 hours");
		}
		DutyType saved = duties.save(new DutyType(trimmed, slots));
		audit.save(new AuditEvent(actor, "DUTY_TYPE_SAVED", "duty_type", String.valueOf(saved.getId()), saved.getName()));
		return saved;
	}
}
