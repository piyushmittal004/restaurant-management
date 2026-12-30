package com.restaurant.management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "extraction_jobs")
public class ExtractionJob {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "image_id")
	private StoredImage image;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JobStatus status = JobStatus.QUEUED;

	private String model;

	@Column(name = "result_json")
	private String resultJson;

	private String error;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "finished_at")
	private Instant finishedAt;

	protected ExtractionJob() {
	}

	public ExtractionJob(StoredImage image) {
		this.image = image;
	}

	public void done(String model, String text) {
		this.status = JobStatus.DONE;
		this.model = model;
		this.resultJson = text;
		this.error = null;
		this.finishedAt = Instant.now();
	}

	public void failed(String error) {
		this.status = JobStatus.FAILED;
		this.error = error;
		this.finishedAt = Instant.now();
	}
}
