package com.restaurant.management.service;

import com.restaurant.management.domain.ExtractionJob;
import com.restaurant.management.domain.PurchaseOrder;
import com.restaurant.management.domain.Role;
import com.restaurant.management.domain.StoredImage;
import com.restaurant.management.domain.UploadStatus;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.domain.Vendor;
import com.restaurant.management.domain.WindowScope;
import com.restaurant.management.repository.ExtractionJobRepository;
import com.restaurant.management.repository.PurchaseOrderRepository;
import com.restaurant.management.repository.StoredImageRepository;
import com.restaurant.management.repository.VendorRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PurchaseOrderService {

	private final WindowService windows;
	private final FileStorage storage;
	private final PurchaseOrderRepository orders;
	private final VendorRepository vendors;
	private final StoredImageRepository images;
	private final ExtractionJobRepository jobs;
	private final PurchaseOrderReader reader;

	public PurchaseOrderService(
		WindowService windows,
		FileStorage storage,
		PurchaseOrderRepository orders,
		VendorRepository vendors,
		StoredImageRepository images,
		ExtractionJobRepository jobs,
		PurchaseOrderReader reader
	) {
		this.windows = windows;
		this.storage = storage;
		this.orders = orders;
		this.vendors = vendors;
		this.images = images;
		this.jobs = jobs;
		this.reader = reader;
	}

	@Transactional
	public PurchaseOrder upload(LocalDate businessDate, Long vendorId, MultipartFile file, UserAccount actor) {
		windows.requireOpen(businessDate, WindowScope.PURCHASE_ORDER);
		Vendor vendor = vendors.findById(vendorId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendor not found"));
		if (!vendor.isActive()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That vendor is not active");
		}
		if (vendor.getSection() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That vendor has no section yet");
		}
		if (orders.existsByBusinessDateAndVendorId(businessDate, vendorId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That vendor's order for this day is already uploaded");
		}
		String key = storage.store(file);
		PurchaseOrder order = orders.save(new PurchaseOrder(businessDate, vendor, actor));
		StoredImage image = images.save(new StoredImage(order, null, null, key, file.getContentType(), actor));
		ExtractionJob job = jobs.save(new ExtractionJob(image));
		read(order, job, image);
		return order;
	}

	private void read(PurchaseOrder order, ExtractionJob job, StoredImage image) {
		if (!reader.configured()) {
			order.readFailed("Reading is not set up");
			job.failed("Reading is not set up");
			return;
		}
		try {
			Resource photo = storage.load(image.getStorageKey());
			String text = reader.read(photo.getContentAsByteArray(), image.getContentType());
			order.read(text);
			job.done(reader.model(), text);
		} catch (IOException | RuntimeException exception) {
			reader.logFailure(exception);
			order.readFailed("Could not read the photo");
			job.failed("Could not read the photo");
		}
	}

	public List<PurchaseOrder> orders(LocalDate businessDate) {
		return orders.findByBusinessDateOrderByIdAsc(businessDate);
	}

	@Transactional
	public PurchaseOrder confirm(Long id, String text, UserAccount actor) {
		PurchaseOrder order = orders.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase order not found"));
		windows.requireOpen(order.getBusinessDate(), WindowScope.PURCHASE_ORDER);
		if (order.getStatus() == UploadStatus.CONFIRMED && actor.getRole() != Role.ADMIN) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That order is already confirmed. Only an admin can change it.");
		}
		String cleaned = OrderText.clean(text);
		if (cleaned.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write at least one item");
		}
		order.confirm(cleaned, actor);
		return order;
	}

	@Transactional
	public void delete(Long id, UserAccount actor) {
		PurchaseOrder order = orders.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase order not found"));
		windows.requireOpen(order.getBusinessDate(), WindowScope.PURCHASE_ORDER);
		if (order.getStatus() == UploadStatus.CONFIRMED && actor.getRole() != Role.ADMIN) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That order is already confirmed. Only an admin can change it.");
		}
		images.findFirstByPurchaseOrderIdOrderByIdAsc(id).ifPresent(image -> {
			jobs.deleteByImageId(image.getId());
			images.delete(image);
		});
		orders.delete(order);
	}

	public Long imageId(Long orderId) {
		return images.findFirstByPurchaseOrderIdOrderByIdAsc(orderId).map(StoredImage::getId).orElse(null);
	}
}
