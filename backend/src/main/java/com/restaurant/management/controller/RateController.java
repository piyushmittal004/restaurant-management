package com.restaurant.management.controller;

import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.RateService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RateController {

	private final RateService rates;
	private final CurrentUserService currentUser;

	public RateController(RateService rates, CurrentUserService currentUser) {
		this.rates = rates;
		this.currentUser = currentUser;
	}

	@GetMapping("/vendors/{vendorId}/rates")
	public List<RateService.EffectiveRate> rates(
		@PathVariable Long vendorId,
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
	) {
		return rates.effectiveRates(vendorId, date);
	}

	@PostMapping("/rates")
	@PreAuthorize("hasRole('ADMIN')")
	public RateResponse setRate(@Valid @RequestBody RateRequest request) {
		var saved = rates.setRate(
			request.itemId(),
			request.vendorId(),
			request.rate(),
			request.unit(),
			request.effectiveOn(),
			currentUser.require()
		);
		return new RateResponse(saved.getId(), saved.getRate(), saved.getUnit(), saved.getEffectiveOn());
	}

	public record RateRequest(
		@NotNull Long itemId,
		@NotNull Long vendorId,
		@NotNull BigDecimal rate,
		@NotBlank(message = "Unit is required") String unit,
		@NotNull LocalDate effectiveOn
	) {
	}

	public record RateResponse(Long id, BigDecimal rate, String unit, LocalDate effectiveOn) {
	}
}
