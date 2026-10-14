package com.restaurant.management.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FileStorage {

	private final Path root;

	public FileStorage(@Value("${app.storage.dir}") String directory) {
		this.root = Path.of(directory).toAbsolutePath();
	}

	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a photo");
		}
		String contentType = file.getContentType() == null ? "" : file.getContentType();
		if (!contentType.startsWith("image/")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a photo");
		}
		String extension = extension(contentType);
		String key = UUID.randomUUID() + extension;
		try {
			Files.createDirectories(root);
			file.transferTo(root.resolve(key));
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the photo");
		}
		return key;
	}

	public Resource load(String key) {
		if (key == null || key.indexOf('/') >= 0 || key.indexOf('\\') >= 0 || key.contains("..")) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found");
		}
		Path path = root.resolve(key).normalize();
		if (!path.startsWith(root) || !Files.isRegularFile(path)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found");
		}
		return new FileSystemResource(path);
	}

	private static String extension(String contentType) {
		return switch (contentType) {
			case "image/png" -> ".png";
			case "image/webp" -> ".webp";
			default -> ".jpg";
		};
	}
}
