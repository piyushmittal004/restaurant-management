package com.restaurant.management.controller;

import com.restaurant.management.domain.PurchaseOrder;
import com.restaurant.management.service.CurrentUserService;
import com.restaurant.management.service.PurchaseOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

	private final PurchaseOrderService orders;
	private final CurrentUserService currentUser;

	public PurchaseOrderController(PurchaseOrderService orders, CurrentUserService currentUser) {
		this.orders = orders;
		this.currentUser = currentUser;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public PurchaseOrderResponse upload(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate businessDate,
		@RequestParam Long vendorId,
		@RequestParam MultipartFile file
	) {
		return response(orders.upload(businessDate, vendorId, file, currentUser.require()));
	}

	@GetMapping
	public List<PurchaseOrderResponse> list(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return orders.orders(date).stream().map(this::response).toList();
	}

	@PutMapping("/{id}")
	public PurchaseOrderResponse confirm(@PathVariable Long id, @Valid @RequestBody ConfirmRequest request) {
		return response(orders.confirm(id, request.text(), currentUser.require()));
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		orders.delete(id, currentUser.require());
	}

	private PurchaseOrderResponse response(PurchaseOrder order) {
		return new PurchaseOrderResponse(
			order.getId(),
			order.getBusinessDate(),
			order.getVendor().getId(),
			order.getVendor().getName(),
			order.getSection().getId(),
			order.getSection().getName(),
			order.getStatus().name(),
			order.getAiText(),
			order.getOrderText(),
			order.getReadError(),
			orders.imageId(order.getId())
		);
	}

	public record ConfirmRequest(@NotBlank(message = "Write at least one item") String text) {
	}

	public record PurchaseOrderResponse(
		Long id,
		LocalDate businessDate,
		Long vendorId,
		String vendorName,
		Long sectionId,
		String sectionName,
		String status,
		String aiText,
		String orderText,
		String readError,
		Long imageId
	) {
	}
}
