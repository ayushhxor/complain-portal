package com.des.hostel.controller;

import com.des.hostel.dto.AdminLoginRequest;
import com.des.hostel.dto.StudentLoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	@PostMapping("/student")
	public ResponseEntity<?> studentLogin(@Valid @RequestBody StudentLoginRequest request) {
		if (!"student".equals(request.getPassword())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", "Invalid student credentials"));
		}
		return ResponseEntity.ok(Map.of(
			"studentId", request.getStudentId(),
			"name", request.getName(),
			"room", request.getRoom()
		));
	}

	@PostMapping("/admin")
	public ResponseEntity<?> adminLogin(@Valid @RequestBody AdminLoginRequest request) {
		if (!"admin".equals(request.getUsername()) || !"admin".equals(request.getPassword())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", "Invalid admin credentials"));
		}
		return ResponseEntity.ok(Map.of("role", "admin"));
	}
}


