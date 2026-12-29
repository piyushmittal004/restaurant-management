package com.restaurant.management.controller;

import com.restaurant.management.domain.StaffMember;
import com.restaurant.management.service.AttendanceService;
import com.restaurant.management.service.AttendanceService.MarkView;
import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.StaffService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StaffController {

	private final StaffService staff;
	private final AttendanceService attendance;
	private final CurrentUserService currentUser;

	public StaffController(StaffService staff, AttendanceService attendance, CurrentUserService currentUser) {
		this.staff = staff;
		this.attendance = attendance;
		this.currentUser = currentUser;
	}

	@GetMapping("/staff")
	public List<StaffResponse> list(@RequestParam(defaultValue = "active") String filter) {
		return staff.list(filter).stream().map(StaffResponse::from).toList();
	}

	@PostMapping("/staff")
	@PreAuthorize("hasRole('ADMIN')")
	public StaffResponse create(@Valid @RequestBody StaffRequest request) {
		return StaffResponse.from(staff.create(
			request.name(),
			request.department(),
			request.designation(),
			request.phone(),
			request.weeklyOff(),
			request.dutyTypeId(),
			request.dailyHours(),
			request.salary(),
			request.joinedOn(),
			request.staysOnPremises(),
			request.aadhaarSubmitted(),
			request.leftOn(),
			currentUser.require()
		));
	}

	@PatchMapping("/staff/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public StaffResponse update(@PathVariable Long id, @Valid @RequestBody StaffRequest request) {
		return StaffResponse.from(staff.update(
			id,
			request.name(),
			request.department(),
			request.designation(),
			request.phone(),
			request.weeklyOff(),
			request.dutyTypeId(),
			request.dailyHours(),
			request.salary(),
			request.joinedOn(),
			request.staysOnPremises(),
			request.aadhaarSubmitted(),
			request.leftOn(),
			currentUser.require()
		));
	}

	@DeleteMapping("/staff/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		staff.delete(id, currentUser.require());
	}

	@GetMapping("/attendance")
	public AttendanceDayResponse day(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		AttendanceService.DayBoard board = attendance.day(date, currentUser.require());
		return new AttendanceDayResponse(
			board.open(),
			board.staff().stream().map(StaffResponse::from).toList(),
			board.marks()
		);
	}

	@GetMapping("/attendance/range")
	public List<MarkView> range(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
	) {
		return attendance.range(from, to);
	}

	@PutMapping("/attendance")
	public MarkView save(@Valid @RequestBody AttendanceRequest request) {
		return attendance.save(request.staffId(), request.businessDate(), request.status(), request.overtimeHours(), currentUser.require());
	}

	@PostMapping("/attendance/submit")
	public List<MarkView> submit(@Valid @RequestBody SubmitRequest request) {
		List<AttendanceService.Entry> entries = request.entries().stream()
			.map(entry -> new AttendanceService.Entry(entry.staffId(), entry.status(), entry.overtimeHours()))
			.toList();
		return attendance.submit(request.businessDate(), entries, currentUser.require());
	}

	public record SubmitRequest(
		@NotNull LocalDate businessDate,
		@NotEmpty(message = "Choose attendance for at least one staff member") List<@NotNull @Valid SubmitEntry> entries
	) {
	}

	public record SubmitEntry(@NotNull Long staffId, @NotBlank String status, BigDecimal overtimeHours) {
	}

	public record StaffRequest(
		@NotBlank(message = "Name is required") String name,
		@NotBlank(message = "Department is required") @Size(max = 120, message = "Department is too long") String department,
		@NotBlank(message = "Designation is required") String designation,
		@NotBlank(message = "Phone number is required") String phone,
		@NotNull(message = "Choose a weekly off day") DayOfWeek weeklyOff,
		@NotNull(message = "Choose a duty timing") Long dutyTypeId,
		@NotNull(message = "Enter the working hours") BigDecimal dailyHours,
		@NotNull(message = "Salary is required") BigDecimal salary,
		@NotNull(message = "Joining date is required") LocalDate joinedOn,
		boolean staysOnPremises,
		boolean aadhaarSubmitted,
		LocalDate leftOn
	) {
	}

	public record StaffResponse(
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
		LocalDate leftOn
	) {
		static StaffResponse from(StaffMember member) {
			return new StaffResponse(
				member.getId(),
				member.getName(),
				member.getDepartment(),
				member.getDesignation(),
				member.getPhone(),
				member.getWeeklyOff(),
				member.getDutyTypeId(),
				member.getDailyHours(),
				member.getSalary(),
				member.getJoinedOn(),
				member.isStaysOnPremises(),
				member.isAadhaarSubmitted(),
				member.getLeftOn()
			);
		}
	}

	public record AttendanceRequest(
		@NotNull Long staffId,
		@NotNull LocalDate businessDate,
		@NotBlank String status,
		BigDecimal overtimeHours
	) {
	}

	public record AttendanceDayResponse(boolean open, List<StaffResponse> staff, List<MarkView> marks) {
	}
}
