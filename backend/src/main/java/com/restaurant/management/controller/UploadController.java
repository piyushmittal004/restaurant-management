package com.restaurant.management.controller;

import com.restaurant.management.domain.ExpenseSheet;
import com.restaurant.management.domain.PurchaseOrder;
import com.restaurant.management.domain.StoredImage;
import com.restaurant.management.domain.VendorBill;
import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.UploadService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class UploadController {

	private final UploadService uploads;
	private final CurrentUserService currentUser;

	public UploadController(UploadService uploads, CurrentUserService currentUser) {
		this.uploads = uploads;
		this.currentUser = currentUser;
	}

	@PostMapping(value = "/purchase-orders", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public PurchaseOrderResponse uploadPurchaseOrder(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate businessDate,
		@RequestParam MultipartFile file
	) {
		PurchaseOrder order = uploads.uploadPurchaseOrder(businessDate, file, currentUser.require());
		return purchaseOrderResponse(order);
	}

	@GetMapping("/purchase-orders")
	public PurchaseOrderResponse purchaseOrder(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		PurchaseOrder order = uploads.purchaseOrder(date);
		return order == null ? null : purchaseOrderResponse(order);
	}

	@PostMapping(value = "/bills", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public BillResponse uploadBill(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate uploadedOn,
		@RequestParam Long vendorId,
		@RequestParam MultipartFile file
	) {
		return billResponse(uploads.uploadBill(uploadedOn, vendorId, file, currentUser.require()));
	}

	@PostMapping(value = "/expense-sheets", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ExpenseSheetResponse uploadExpenseSheet(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate businessDate,
		@RequestParam MultipartFile file
	) {
		ExpenseSheet sheet = uploads.uploadExpenseSheet(businessDate, file, currentUser.require());
		return expenseSheetResponse(sheet);
	}

	@GetMapping("/expense-sheets")
	public ExpenseSheetResponse expenseSheet(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		ExpenseSheet sheet = uploads.expenseSheet(date);
		return sheet == null ? null : expenseSheetResponse(sheet);
	}

	@GetMapping("/bills")
	public List<BillResponse> bills(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return uploads.bills(date).stream().map(this::billResponse).toList();
	}

	@GetMapping("/images/{id}")
	public ResponseEntity<Resource> image(@PathVariable Long id) {
		currentUser.require();
		StoredImage image = uploads.image(id);
		MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
		if (image.getContentType() != null) {
			try {
				mediaType = MediaType.parseMediaType(image.getContentType());
			} catch (IllegalArgumentException ignored) {
				mediaType = MediaType.APPLICATION_OCTET_STREAM;
			}
		}
		return ResponseEntity.ok().contentType(mediaType).body(uploads.load(image));
	}

	private PurchaseOrderResponse purchaseOrderResponse(PurchaseOrder order) {
		return new PurchaseOrderResponse(
			order.getId(),
			order.getBusinessDate(),
			order.getStatus().name(),
			uploads.purchaseOrderImageId(order.getId())
		);
	}

	private ExpenseSheetResponse expenseSheetResponse(ExpenseSheet sheet) {
		return new ExpenseSheetResponse(
			sheet.getId(),
			sheet.getBusinessDate(),
			sheet.getStatus().name(),
			uploads.expenseSheetImageId(sheet.getId())
		);
	}

	private BillResponse billResponse(VendorBill bill) {
		return new BillResponse(
			bill.getId(),
			bill.getVendor().getId(),
			bill.getVendor().getName(),
			bill.getUploadedOn(),
			bill.getStatus().name(),
			uploads.billImageId(bill.getId())
		);
	}

	public record PurchaseOrderResponse(Long id, LocalDate businessDate, String status, Long imageId) {
	}

	public record ExpenseSheetResponse(Long id, LocalDate businessDate, String status, Long imageId) {
	}

	public record BillResponse(Long id, Long vendorId, String vendorName, LocalDate uploadedOn, String status, Long imageId) {
	}
}
