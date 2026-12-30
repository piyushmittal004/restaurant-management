package com.restaurant.management.controller;

import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.MonthlyReportService;
import com.restaurant.management.service.SalaryAdvanceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MonthlyReportController {

	private final MonthlyReportService reports;
	private final SalaryAdvanceService advances;
	private final CurrentUserService currentUser;

	public MonthlyReportController(MonthlyReportService reports, SalaryAdvanceService advances, CurrentUserService currentUser) {
		this.reports = reports;
		this.advances = advances;
		this.currentUser = currentUser;
	}

	@GetMapping("/salary")
	@PreAuthorize("hasRole('ADMIN')")
	public MonthlyReportService.SalaryReport salary(@RequestParam String month) {
		return reports.salary(MonthlyReportService.parse(month));
	}

	@PostMapping("/salary/advances")
	@PreAuthorize("hasRole('ADMIN')")
	public MonthlyReportService.AdvanceView addAdvance(@Valid @RequestBody AdvanceRequest request) {
		return MonthlyReportService.AdvanceView.from(
			advances.add(request.staffId(), request.givenOn(), request.amount(), request.note(), currentUser.require())
		);
	}

	@DeleteMapping("/salary/advances/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeAdvance(@PathVariable Long id) {
		advances.remove(id, currentUser.require());
	}

	@GetMapping("/attendance/anomalies")
	public MonthlyReportService.AnomalyReport anomalies(@RequestParam String month) {
		return reports.anomalies(MonthlyReportService.parse(month));
	}

	public record AdvanceRequest(
		@NotNull(message = "Choose a staff member") Long staffId,
		@NotNull(message = "Choose the advance date") LocalDate givenOn,
		@NotNull(message = "Enter a valid advance amount") BigDecimal amount,
		@Size(max = 200, message = "The note is too long") String note
	) {
	}
}
