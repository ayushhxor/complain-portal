package com.des.hostel.model;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

public class Complaint {
	private static final AtomicLong SEQ = new AtomicLong(1);

	public enum Status {
		OPEN,
		IN_PROGRESS,
		RESOLVED
	}

	private final long id;

	@NotBlank
	private final String studentId;

	@NotBlank
	private final String studentName;

	@NotBlank
	private final String room;

	@NotBlank
	private final String category;

	@NotBlank
	private final String title;

	@NotBlank
	private final String description;

	private Status status;

	private final LocalDateTime createdAt;

	public Complaint(String studentId, String studentName, String room, String category, String title, String description) {
		this.id = SEQ.getAndIncrement();
		this.studentId = studentId;
		this.studentName = studentName;
		this.room = room;
		this.category = category;
		this.title = title;
		this.description = description;
		this.status = Status.OPEN;
		this.createdAt = LocalDateTime.now();
	}

	public long getId() {
		return id;
	}

	public String getStudentId() {
		return studentId;
	}

	public String getStudentName() {
		return studentName;
	}

	public String getRoom() {
		return room;
	}

	public String getCategory() {
		return category;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}


