package com.restaurant.management.service;

import com.restaurant.management.domain.ExpenseSheet;
import com.restaurant.management.domain.ExtractionJob;
import com.restaurant.management.domain.PurchaseOrder;
import com.restaurant.management.domain.StoredImage;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.domain.VendorBill;
import com.restaurant.management.domain.WindowScope;
import com.restaurant.management.repository.ExpenseSheetRepository;
import com.restaurant.management.repository.ExtractionJobRepository;
import com.restaurant.management.repository.PurchaseOrderRepository;
import com.restaurant.management.repository.StoredImageRepository;
import com.restaurant.management.repository.VendorBillRepository;
import com.restaurant.management.repository.VendorRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UploadService {

	private final WindowService windows;
	private final FileStorage storage;
	private final PurchaseOrderRepository purchaseOrders;
	private final VendorBillRepository bills;
	private final VendorRepository vendors;
	private final StoredImageRepository images;
	private final ExtractionJobRepository jobs;
	private final ExpenseSheetRepository expenseSheets;

	public UploadService(
		WindowService windows,
		FileStorage storage,
		PurchaseOrderRepository purchaseOrders,
		VendorBillRepository bills,
		VendorRepository vendors,
		StoredImageRepository images,
		ExtractionJobRepository jobs,
		ExpenseSheetRepository expenseSheets
	) {
		this.windows = windows;
		this.storage = storage;
		this.purchaseOrders = purchaseOrders;
		this.bills = bills;
		this.vendors = vendors;
		this.images = images;
		this.jobs = jobs;
		this.expenseSheets = expenseSheets;
	}

	@Transactional
	public PurchaseOrder uploadPurchaseOrder(LocalDate businessDate, MultipartFile file, UserAccount actor) {
		windows.requireOpen(businessDate, WindowScope.PURCHASE_ORDER);
		if (purchaseOrders.existsByBusinessDate(businessDate)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A purchase order for that date is already uploaded");
		}
		String key = storage.store(file);
		PurchaseOrder order = purchaseOrders.save(new PurchaseOrder(businessDate, actor));
		StoredImage image = images.save(new StoredImage(order, null, null, key, file.getContentType(), actor));
		jobs.save(new ExtractionJob(image));
		return order;
	}

	public PurchaseOrder purchaseOrder(LocalDate businessDate) {
		return purchaseOrders.findByBusinessDate(businessDate).orElse(null);
	}

	@Transactional
	public VendorBill uploadBill(LocalDate uploadedOn, Long vendorId, MultipartFile file, UserAccount actor) {
		windows.requireOpen(uploadedOn, WindowScope.BILL);
		var vendor = vendors.findById(vendorId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		String key = storage.store(file);
		VendorBill bill = bills.save(new VendorBill(vendor, uploadedOn, "UNREAD", actor));
		StoredImage image = images.save(new StoredImage(null, bill, null, key, file.getContentType(), actor));
		jobs.save(new ExtractionJob(image));
		return bill;
	}

	public List<VendorBill> bills(LocalDate uploadedOn) {
		return bills.findByUploadedOnOrderByCreatedAtAsc(uploadedOn);
	}

	@Transactional
	public ExpenseSheet uploadExpenseSheet(LocalDate businessDate, MultipartFile file, UserAccount actor) {
		windows.requireToday(businessDate);
		if (expenseSheets.existsByBusinessDate(businessDate)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "An expense sheet for that date is already uploaded");
		}
		String key = storage.store(file);
		ExpenseSheet sheet = expenseSheets.save(new ExpenseSheet(businessDate, actor));
		StoredImage image = images.save(new StoredImage(null, null, sheet, key, file.getContentType(), actor));
		jobs.save(new ExtractionJob(image));
		return sheet;
	}

	public ExpenseSheet expenseSheet(LocalDate businessDate) {
		return expenseSheets.findByBusinessDate(businessDate).orElse(null);
	}

	public Long purchaseOrderImageId(Long purchaseOrderId) {
		return images.findFirstByPurchaseOrderIdOrderByIdAsc(purchaseOrderId).map(StoredImage::getId).orElse(null);
	}

	public Long billImageId(Long billId) {
		return images.findFirstByBillIdOrderByIdAsc(billId).map(StoredImage::getId).orElse(null);
	}

	public Long expenseSheetImageId(Long expenseSheetId) {
		return images.findFirstByExpenseSheetIdOrderByIdAsc(expenseSheetId).map(StoredImage::getId).orElse(null);
	}

	public StoredImage image(Long id) {
		return images.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found"));
	}

	public Resource load(StoredImage image) {
		return storage.load(image.getStorageKey());
	}
}
