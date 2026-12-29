package com.restaurant.management.controller;

import com.restaurant.management.service.MonthlyReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MonthlyReportController {

	private final MonthlyReportService reports;

	public MonthlyReportController(MonthlyReportService reports) {
		this.reports = reports;
	}

	@GetMapping("/salary")
	@PreAuthorize("hasRole('ADMIN')")
	public MonthlyReportService.SalaryReport salary(@RequestParam String month) {
		return reports.salary(MonthlyReportService.parse(month));
	}

	@GetMapping("/attendance/anomalies")
	public MonthlyReportService.AnomalyReport anomalies(@RequestParam String month) {
		return reports.anomalies(MonthlyReportService.parse(month));
	}
}
