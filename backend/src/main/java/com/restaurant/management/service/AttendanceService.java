package com.restaurant.management.service;

import com.restaurant.management.domain.AttendanceMark;
import com.restaurant.management.domain.AttendanceStatus;
import com.restaurant.management.domain.Role;
import com.restaurant.management.domain.StaffMember;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.AttendanceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AttendanceService {

	private final AttendanceRepository attendance;
	private final StaffService staff;
	private final WindowService windows;

	public AttendanceService(AttendanceRepository attendance, StaffService staff, WindowService windows) {
		this.attendance = attendance;
		this.staff = staff;
		this.windows = windows;
	}

	@Transactional(readOnly = true)
	public DayBoard day(LocalDate date, UserAccount actor) {
		List<StaffMember> working = staff.employedOn(date);
		List<MarkView> marks = views(date, date);
		return new DayBoard(windows.attendanceOpenFor(date, actor), working, marks);
	}

	@Transactional(readOnly = true)
	public List<MarkView> range(LocalDate from, LocalDate to) {
		if (to.isBefore(from)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The end date is before the start date");
		}
		return views(from, to);
	}

	@Transactional
	public MarkView save(Long staffId, LocalDate date, String statusCode, BigDecimal overtimeHours, UserAccount actor) {
		windows.requireAttendance(date, actor);
		StaffMember member = staff.require(staffId);
		if (!member.employedOn(date)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That staff was not working on that day");
		}
		AttendanceStatus status = AttendanceStatus.fromCode(statusCode);
		BigDecimal overtime = normalizeOvertime(overtimeHours);
		AttendanceMark mark = attendance.findByStaffIdAndBusinessDate(staffId, date).orElse(null);
		if (mark == null) {
			try {
				mark = attendance.saveAndFlush(new AttendanceMark(member, date, status, overtime, actor));
			} catch (DataIntegrityViolationException exception) {
				throw alreadySubmitted();
			}
		} else if (actor.getRole() != Role.ADMIN) {
			throw alreadySubmitted();
		} else {
			mark.revise(status, overtime, actor);
		}
		return toView(mark, toneFor(mark));
	}

	@Transactional
	public List<MarkView> submit(LocalDate date, List<Entry> entries, UserAccount actor) {
		windows.requireAttendance(date, actor);
		Set<Long> seen = new HashSet<>();
		for (Entry entry : entries) {
			if (!seen.add(entry.staffId())) {
				throw alreadySubmitted();
			}
			save(entry.staffId(), date, entry.status(), entry.overtimeHours(), actor);
		}
		return views(date, date);
	}

	private static ResponseStatusException alreadySubmitted() {
		return new ResponseStatusException(HttpStatus.CONFLICT, "This attendance is already submitted. Only an admin can change it.");
	}

	private List<MarkView> views(LocalDate from, LocalDate to) {
		LocalDate weekFrom = WeeklyOffRules.weekStart(from);
		LocalDate weekTo = WeeklyOffRules.weekStart(to).plusDays(6);
		List<AttendanceMark> wide = attendance.findByBusinessDateBetweenOrderByBusinessDateAsc(weekFrom, weekTo);
		Map<String, Long> weeklyOffs = new HashMap<>();
		for (AttendanceMark mark : wide) {
			if (mark.getStatus() == AttendanceStatus.WEEKLY_OFF) {
				String key = mark.getStaff().getId() + ":" + WeeklyOffRules.weekStart(mark.getBusinessDate());
				weeklyOffs.merge(key, 1L, Long::sum);
			}
		}
		return wide.stream()
			.filter(mark -> !mark.getBusinessDate().isBefore(from) && !mark.getBusinessDate().isAfter(to))
			.map(mark -> toView(mark, tone(mark, weeklyOffs)))
			.toList();
	}

	private String toneFor(AttendanceMark mark) {
		if (mark.getStatus() != AttendanceStatus.WEEKLY_OFF) {
			return "NONE";
		}
		LocalDate start = WeeklyOffRules.weekStart(mark.getBusinessDate());
		long count = attendance.findByBusinessDateBetweenOrderByBusinessDateAsc(start, start.plusDays(6)).stream()
			.filter(row -> row.getStaff().getId().equals(mark.getStaff().getId()))
			.filter(row -> row.getStatus() == AttendanceStatus.WEEKLY_OFF)
			.count();
		return WeeklyOffRules.tone(mark.getStaff().getWeeklyOff(), mark.getBusinessDate(), true, count);
	}

	private static String tone(AttendanceMark mark, Map<String, Long> weeklyOffs) {
		long count = weeklyOffs.getOrDefault(mark.getStaff().getId() + ":" + WeeklyOffRules.weekStart(mark.getBusinessDate()), 0L);
		return WeeklyOffRules.tone(mark.getStaff().getWeeklyOff(), mark.getBusinessDate(), mark.getStatus() == AttendanceStatus.WEEKLY_OFF, count);
	}

	private static MarkView toView(AttendanceMark mark, String tone) {
		return new MarkView(
			mark.getId(),
			mark.getStaff().getId(),
			mark.getBusinessDate(),
			mark.getStatus().code(),
			mark.getOvertimeHours(),
			tone
		);
	}

	private static BigDecimal normalizeOvertime(BigDecimal overtimeHours) {
		if (overtimeHours == null || overtimeHours.signum() == 0) {
			return null;
		}
		if (overtimeHours.signum() < 0 || overtimeHours.compareTo(new BigDecimal("24")) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the overtime hours");
		}
		return overtimeHours;
	}

	public record Entry(Long staffId, String status, BigDecimal overtimeHours) {
	}

	public record DayBoard(boolean open, List<StaffMember> staff, List<MarkView> marks) {
	}

	public record MarkView(Long id, Long staffId, LocalDate businessDate, String status, BigDecimal overtimeHours, String weeklyOffTone) {
	}
}
