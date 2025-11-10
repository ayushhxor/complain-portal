package com.des.hostel.store;

import com.des.hostel.model.Complaint;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class InMemoryStore {
	private final List<Complaint> complaints = new ArrayList<>();

	public synchronized Complaint addComplaint(Complaint complaint) {
		complaints.add(complaint);
		return complaint;
	}

	public synchronized List<Complaint> getAllComplaints() {
		return Collections.unmodifiableList(new ArrayList<>(complaints));
	}

	public synchronized List<Complaint> getComplaintsByStudent(String studentId) {
		return complaints.stream()
			.filter(c -> Objects.equals(c.getStudentId(), studentId))
			.collect(Collectors.toList());
	}

	public synchronized void updateStatus(long complaintId, Complaint.Status status) {
		complaints.stream()
			.filter(c -> c.getId() == complaintId)
			.findFirst()
			.ifPresent(c -> c.setStatus(status));
	}
}


