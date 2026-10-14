package com.restaurant.management.controller;

import com.restaurant.management.domain.WindowScope;
import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.WindowService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WindowController {

	private final WindowService windows;
	private final CurrentUserService currentUser;

	public WindowController(WindowService windows, CurrentUserService currentUser) {
		this.windows = windows;
		this.currentUser = currentUser;
	}

	@GetMapping("/settings")
	public SettingsResponse settings() {
		var setting = windows.settings();
		return new SettingsResponse(setting.getTimezone(), setting.getPoCutoff(), setting.getBillCutoff());
	}

	@PutMapping("/settings/cutoffs")
	@PreAuthorize("hasRole('ADMIN')")
	public SettingsResponse updateCutoffs(@RequestBody CutoffRequest request) {
		var setting = windows.updateCutoffs(request.poCutoff(), request.billCutoff(), currentUser.require());
		return new SettingsResponse(setting.getTimezone(), setting.getPoCutoff(), setting.getBillCutoff());
	}

	@GetMapping("/days/{date}")
	public WindowService.DayWindow day(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return windows.status(date);
	}

	@PostMapping("/days/{date}/reopen")
	@PreAuthorize("hasRole('ADMIN')")
	public WindowService.DayWindow reopen(
		@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
		@Valid @RequestBody ReopenRequest request
	) {
		return windows.reopen(date, request.scope(), request.until(), currentUser.require());
	}

	public record SettingsResponse(String timezone, LocalTime poCutoff, LocalTime billCutoff) {
	}

	public record CutoffRequest(LocalTime poCutoff, LocalTime billCutoff) {
	}

	public record ReopenRequest(@NotNull WindowScope scope, @NotNull LocalDateTime until) {
	}
}
