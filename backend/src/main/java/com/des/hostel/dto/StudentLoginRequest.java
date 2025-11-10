package com.des.hostel.dto;

import jakarta.validation.constraints.NotBlank;

public class StudentLoginRequest {
	@NotBlank
	private String studentId;
	@NotBlank
	private String password;
	@NotBlank
	private String name;
	@NotBlank
	private String room;

	public String getStudentId() {
		return studentId;
	}

	public void setStudentId(String studentId) {
		this.studentId = studentId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRoom() {
		return room;
	}

	public void setRoom(String room) {
		this.room = room;
	}
}


