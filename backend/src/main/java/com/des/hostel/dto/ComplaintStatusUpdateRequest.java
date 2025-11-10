package com.des.hostel.dto;

import com.des.hostel.model.Complaint;
import jakarta.validation.constraints.NotNull;

public class ComplaintStatusUpdateRequest {
	@NotNull
	private Complaint.Status status;

	public Complaint.Status getStatus() {
		return status;
	}

	public void setStatus(Complaint.Status status) {
		this.status = status;
	}
}


