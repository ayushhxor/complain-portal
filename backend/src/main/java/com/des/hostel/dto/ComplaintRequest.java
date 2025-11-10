package com.des.hostel.dto;

import jakarta.validation.constraints.NotBlank;

public class ComplaintRequest {
	@NotBlank
	private String studentId;
	@NotBlank
	private String studentName;
	@NotBlank
	private String room;
	@NotBlank
	private String category;
	@NotBlank
	private String title;
	@NotBlank
	private String description;

	public String getStudentId() {
		return studentId;
	}

	public void setStudentId(String studentId) {
		this.studentId = studentId;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getRoom() {
		return room;
	}

	public void setRoom(String room) {
		this.room = room;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}


