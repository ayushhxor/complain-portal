package hostel.store;

import hostel.model.Complaint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class InMemoryStore {
	private static final InMemoryStore INSTANCE = new InMemoryStore();

	private final List<Complaint> complaints;

	private InMemoryStore() {
		this.complaints = new ArrayList<>();
	}

	public static InMemoryStore getInstance() {
		return INSTANCE;
	}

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
		for (Complaint c : complaints) {
			if (c.getId() == complaintId) {
				c.setStatus(status);
				break;
			}
		}
	}
}


