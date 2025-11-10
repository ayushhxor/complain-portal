package com.des.hostel.dto;

import com.des.hostel.model.Complaint;

import java.time.LocalDateTime;

public class ComplaintResponse {
	private long id;
	private String studentId;
	private String studentName;
	private String room;
	private String category;
	private String title;
	private String description;
	private Complaint.Status status;
	private LocalDateTime createdAt;

	public static ComplaintResponse from(Complaint complaint) {
		ComplaintResponse response = new ComplaintResponse();
		response.id = complaint.getId();
		response.studentId = complaint.getStudentId();
		response.studentName = complaint.getStudentName();
		response.room = complaint.getRoom();
		response.category = complaint.getCategory();
		response.title = complaint.getTitle();
		response.description = complaint.getDescription();
		response.status = complaint.getStatus();
		response.createdAt = complaint.getCreatedAt();
		return response;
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

	public Complaint.Status getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}


