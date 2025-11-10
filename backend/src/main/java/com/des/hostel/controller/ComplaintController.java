package com.des.hostel.controller;

import com.des.hostel.dto.ComplaintRequest;
import com.des.hostel.dto.ComplaintResponse;
import com.des.hostel.dto.ComplaintStatusUpdateRequest;
import com.des.hostel.model.Complaint;
import com.des.hostel.store.InMemoryStore;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {
	private final InMemoryStore store;

	public ComplaintController(InMemoryStore store) {
		this.store = store;
	}

	@PostMapping
	public ResponseEntity<ComplaintResponse> createComplaint(@Valid @RequestBody ComplaintRequest request) {
		Complaint created = store.addComplaint(new Complaint(
			request.getStudentId(),
			request.getStudentName(),
			request.getRoom(),
			request.getCategory(),
			request.getTitle(),
			request.getDescription()
		));
		return ResponseEntity.ok(ComplaintResponse.from(created));
	}

	@GetMapping
	public ResponseEntity<List<ComplaintResponse>> listComplaints(@RequestParam(required = false) String studentId) {
		List<Complaint> items = (studentId != null && !studentId.isBlank())
			? store.getComplaintsByStudent(studentId)
			: store.getAllComplaints();
		List<ComplaintResponse> responses = items.stream()
			.map(ComplaintResponse::from)
			.collect(Collectors.toList());
		return ResponseEntity.ok(responses);
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<Void> updateStatus(@PathVariable long id, @Valid @RequestBody ComplaintStatusUpdateRequest request) {
		store.updateStatus(id, request.getStatus());
		return ResponseEntity.noContent().build();
	}
}


