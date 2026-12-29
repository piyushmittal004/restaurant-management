package com.restaurant.management.service;

import com.restaurant.management.domain.AttendanceMark;
import com.restaurant.management.domain.StaffMember;
import com.restaurant.management.repository.AttendanceRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MonthlyReportService {

	private final AttendanceRepository attendance;
	private final StaffService staff;
	private final WindowService windows;

	public MonthlyReportService(AttendanceRepository attendance, StaffService staff, WindowService windows) {
		this.attendance = attendance;
		this.staff = staff;
		this.windows = windows;
	}

	public static YearMonth parse(String month) {
		try {
			return YearMonth.parse(month);
		} catch (DateTimeParseException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a month");
		}
	}

	@Transactional(readOnly = true)
	public SalaryReport salary(YearMonth month) {
		LocalDate from = month.atDay(1);
		LocalDate to = month.atEndOfMonth();
		LocalDate today = windows.today();
		LocalDate counted = to.isAfter(today) ? today : to;
		Map<Long, List<AttendanceMark>> marks = byStaff(
			WeeklyOffRules.weekStart(from),
			WeeklyOffRules.weekStart(to).plusDays(6)
		);
		List<SalaryRow> rows = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO.setScale(2);
		for (StaffMember member : staff.list("all")) {
			List<SalaryRules.Day> days = marks.getOrDefault(member.getId(), List.of()).stream()
				.map(mark -> new SalaryRules.Day(mark.getBusinessDate(), mark.getStatus(), mark.getOvertimeHours()))
				.toList();
			long inMonth = days.stream().filter(day -> YearMonth.from(day.date()).equals(month)).count();
			if (inMonth == 0 && !covers(member, from, to)) {
				continue;
			}
			SalaryRules.Pay pay = SalaryRules.calculate(month, member.getSalary(), member.getDailyHours(), member.getWeeklyOff(), days);
			int expected = 0;
			for (LocalDate day = from; !day.isAfter(counted); day = day.plusDays(1)) {
				if (member.employedOn(day)) {
					expected++;
				}
			}
			int notMarked = (int) Math.max(0, expected - inMonth);
			rows.add(new SalaryRow(member.getId(), member.getName(), member.getDepartment(), member.getDesignation(),
				member.getSalary(), member.getDailyHours(), notMarked, pay));
			total = total.add(pay.totalPay());
		}
		return new SalaryReport(month.toString(), month.lengthOfMonth(), rows, total);
	}

	@Transactional(readOnly = true)
	public AnomalyReport anomalies(YearMonth month) {
		Map<Long, List<AttendanceMark>> marks = byStaff(month.atDay(1), month.atEndOfMonth());
		Map<AnomalyRules.Kind, Integer> totals = emptyCounts();
		List<AnomalyRow> rows = new ArrayList<>();
		for (StaffMember member : staff.list("all")) {
			Map<AnomalyRules.Kind, Integer> counts = emptyCounts();
			List<Anomaly> found = new ArrayList<>();
			for (AttendanceMark mark : marks.getOrDefault(member.getId(), List.of())) {
				AnomalyRules.Kind kind = AnomalyRules.kind(member.getWeeklyOff(), mark.getBusinessDate(), mark.getStatus());
				if (kind == null) {
					continue;
				}
				counts.merge(kind, 1, Integer::sum);
				totals.merge(kind, 1, Integer::sum);
				found.add(new Anomaly(mark.getBusinessDate(), mark.getStatus().code(), kind));
			}
			if (!found.isEmpty()) {
				rows.add(new AnomalyRow(member.getId(), member.getName(), member.getDepartment(), member.getDesignation(),
					member.getWeeklyOff(), found.size(), counts, found));
			}
		}
		rows.sort((a, b) -> Integer.compare(b.total(), a.total()));
		int total = totals.values().stream().mapToInt(Integer::intValue).sum();
		return new AnomalyReport(month.toString(), total, totals, rows);
	}

	private Map<Long, List<AttendanceMark>> byStaff(LocalDate from, LocalDate to) {
		return attendance.findByBusinessDateBetweenOrderByBusinessDateAsc(from, to).stream()
			.collect(Collectors.groupingBy(mark -> mark.getStaff().getId()));
	}

	private static boolean covers(StaffMember member, LocalDate from, LocalDate to) {
		return !member.getJoinedOn().isAfter(to) && (member.getLeftOn() == null || !member.getLeftOn().isBefore(from));
	}

	private static Map<AnomalyRules.Kind, Integer> emptyCounts() {
		Map<AnomalyRules.Kind, Integer> counts = new EnumMap<>(AnomalyRules.Kind.class);
		for (AnomalyRules.Kind kind : AnomalyRules.Kind.values()) {
			counts.put(kind, 0);
		}
		return counts;
	}

	public record SalaryReport(String month, int daysInMonth, List<SalaryRow> staff, BigDecimal totalPay) {
	}

	public record SalaryRow(Long staffId, String name, String department, String designation, BigDecimal salary,
		BigDecimal dailyHours, int notMarked, SalaryRules.Pay pay) {
	}

	public record AnomalyReport(String month, int total, Map<AnomalyRules.Kind, Integer> counts, List<AnomalyRow> staff) {
	}

	public record AnomalyRow(Long staffId, String name, String department, String designation, DayOfWeek weeklyOff,
		int total, Map<AnomalyRules.Kind, Integer> counts, List<Anomaly> anomalies) {
	}

	public record Anomaly(LocalDate businessDate, String status, AnomalyRules.Kind kind) {
	}
}
