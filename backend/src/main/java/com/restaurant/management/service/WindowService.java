package com.restaurant.management.service;

import com.restaurant.management.domain.AppSetting;
import com.restaurant.management.domain.AuditEvent;
import com.restaurant.management.domain.OperatingDay;
import com.restaurant.management.domain.Role;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.domain.WindowScope;
import com.restaurant.management.repository.AppSettingRepository;
import com.restaurant.management.repository.AuditEventRepository;
import com.restaurant.management.repository.ExpenseSheetRepository;
import com.restaurant.management.repository.OperatingDayRepository;
import com.restaurant.management.repository.PurchaseOrderRepository;
import com.restaurant.management.repository.VendorBillRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WindowService {

	private final AppSettingRepository settings;
	private final OperatingDayRepository days;
	private final PurchaseOrderRepository purchaseOrders;
	private final VendorBillRepository bills;
	private final ExpenseSheetRepository expenseSheets;
	private final AuditEventRepository audit;

	public WindowService(
		AppSettingRepository settings,
		OperatingDayRepository days,
		PurchaseOrderRepository purchaseOrders,
		VendorBillRepository bills,
		ExpenseSheetRepository expenseSheets,
		AuditEventRepository audit
	) {
		this.settings = settings;
		this.days = days;
		this.purchaseOrders = purchaseOrders;
		this.bills = bills;
		this.expenseSheets = expenseSheets;
		this.audit = audit;
	}

	public LocalDate today() {
		return LocalDate.now(ZoneId.of(settings().getTimezone()));
	}

	public void requireToday(LocalDate businessDate) {
		if (!businessDate.equals(today())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The expense sheet can only be uploaded on the day it is dated");
		}
	}

	public AppSetting settings() {
		return settings.findById(1).orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Settings are missing"));
	}

	public DayWindow status(LocalDate businessDate) {
		AppSetting setting = settings();
		LocalDateTime now = LocalDateTime.now(ZoneId.of(setting.getTimezone()));
		var day = days.findById(businessDate).orElse(null);
		boolean purchaseOrderOpen = DayWindowRules.isOpen(
			now,
			businessDate,
			setting.getPoCutoff(),
			day == null ? null : day.getPoReopenedUntil()
		);
		boolean billOpen = DayWindowRules.isOpen(
			now,
			businessDate,
			setting.getBillCutoff(),
			day == null ? null : day.getBillReopenedUntil()
		);
		boolean attendanceOpen = DayWindowRules.attendanceOpen(now, businessDate);
		return new DayWindow(
			businessDate,
			setting.getTimezone(),
			setting.getPoCutoff(),
			setting.getBillCutoff(),
			purchaseOrderOpen,
			billOpen,
			purchaseOrders.existsByBusinessDate(businessDate),
			bills.findByUploadedOnOrderByCreatedAtAsc(businessDate).size(),
			businessDate.equals(LocalDate.now(ZoneId.of(setting.getTimezone()))),
			expenseSheets.existsByBusinessDate(businessDate),
			attendanceOpen
		);
	}

	public boolean attendanceOpenFor(LocalDate businessDate, UserAccount actor) {
		return DayWindowRules.attendanceOpenFor(today(), businessDate, actor.getRole() == Role.ADMIN);
	}

	public void requireAttendance(LocalDate businessDate, UserAccount actor) {
		if (businessDate.isAfter(today())) {
			throw new ResponseStatusException(HttpStatus.LOCKED, "Attendance cannot be marked for a future day");
		}
		if (!attendanceOpenFor(businessDate, actor)) {
			throw new ResponseStatusException(HttpStatus.LOCKED, "That day's attendance is locked. Only an admin can submit it.");
		}
	}

	public void requireOpen(LocalDate businessDate, WindowScope scope) {
		DayWindow window = status(businessDate);
		boolean open = switch (scope) {
			case PURCHASE_ORDER -> window.purchaseOrderOpen();
			case BILL -> window.billOpen();
			case ATTENDANCE -> window.attendanceOpen();
		};
		if (!open) {
			throw new ResponseStatusException(HttpStatus.LOCKED, "That day's upload is closed. An admin can open it again.");
		}
	}

	@Transactional
	public AppSetting updateCutoffs(LocalTime poCutoff, LocalTime billCutoff, UserAccount admin) {
		AppSetting setting = settings();
		setting.updateCutoffs(poCutoff, billCutoff);
		audit.save(new AuditEvent(admin, "CUTOFFS_SET", "app_settings", "1", "po=" + poCutoff + " bill=" + billCutoff));
		return setting;
	}

	@Transactional
	public DayWindow reopen(LocalDate businessDate, WindowScope scope, LocalDateTime until, UserAccount admin) {
		AppSetting setting = settings();
		LocalDateTime now = LocalDateTime.now(ZoneId.of(setting.getTimezone()));
		if (!until.isAfter(now)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The new deadline has to be in the future");
		}
		OperatingDay day = days.findById(businessDate).orElseGet(() -> days.save(new OperatingDay(businessDate)));
		switch (scope) {
			case PURCHASE_ORDER -> day.reopenPurchaseOrder(until, admin);
			case BILL -> day.reopenBills(until, admin);
			case ATTENDANCE -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An admin marks past attendance directly");
		}
		audit.save(new AuditEvent(admin, "DAY_REOPENED", "operating_day", businessDate.toString(), scope + " until " + until));
		return status(businessDate);
	}

	public record DayWindow(
		LocalDate businessDate,
		String timezone,
		LocalTime poCutoff,
		LocalTime billCutoff,
		boolean purchaseOrderOpen,
		boolean billOpen,
		boolean purchaseOrderUploaded,
		int billCount,
		boolean expenseSheetOpen,
		boolean expenseSheetUploaded,
		boolean attendanceOpen
	) {
	}
}
