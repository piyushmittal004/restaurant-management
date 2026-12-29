package com.restaurant.management.controller;

import com.restaurant.management.domain.DutySlot;
import com.restaurant.management.domain.DutyType;
import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.DutyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DutyController {

	private final DutyService duties;
	private final CurrentUserService currentUser;

	public DutyController(DutyService duties, CurrentUserService currentUser) {
		this.duties = duties;
		this.currentUser = currentUser;
	}

	@GetMapping("/duty-types")
	public List<DutyResponse> list() {
		return duties.list().stream().map(DutyResponse::from).toList();
	}

	@PostMapping("/duty-types")
	@PreAuthorize("hasRole('ADMIN')")
	public DutyResponse create(@Valid @RequestBody DutyRequest request) {
		List<DutySlot> slots = request.slots().stream()
			.map(slot -> new DutySlot(slot.startsAt(), slot.endsAt()))
			.toList();
		return DutyResponse.from(duties.create(request.name(), slots, currentUser.require()));
	}

	public record Slot(
		@NotNull(message = "Enter the duty times") LocalTime startsAt,
		@NotNull(message = "Enter the duty times") LocalTime endsAt
	) {
	}

	public record DutyRequest(
		@NotBlank(message = "Duty name is required") @Size(max = 120, message = "Duty name is too long") String name,
		@NotEmpty(message = "Enter the duty times") @Size(max = 4, message = "A duty can have up to 4 periods") List<@NotNull @Valid Slot> slots
	) {
	}

	public record DutyResponse(Long id, String name, List<Slot> slots) {
		static DutyResponse from(DutyType duty) {
			return new DutyResponse(
				duty.getId(),
				duty.getName(),
				duty.getSlots().stream().map(slot -> new Slot(slot.getStartsAt(), slot.getEndsAt())).toList()
			);
		}
	}
}
