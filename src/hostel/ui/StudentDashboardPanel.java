package hostel.ui;

import hostel.model.Complaint;
import hostel.store.InMemoryStore;
import hostel.ui.components.ComplaintTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class StudentDashboardPanel extends JPanel {
	private final InMemoryStore store;
	private final Runnable onLogout;

	private String studentId;
	private String studentName;
	private String room;

	private final JComboBox<String> categoryCombo;
	private final JTextField titleField;
	private final JTextArea descArea;
	private final ComplaintTableModel tableModel;

	public StudentDashboardPanel(String studentId, String studentName, String room, Runnable onLogout) {
		this.store = InMemoryStore.getInstance();
		this.onLogout = onLogout;
		this.studentId = studentId;
		this.studentName = studentName;
		this.room = room;

		setLayout(new BorderLayout(12, 12));
		setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel top = new JPanel(new GridBagLayout());
		GridBagConstraints gc = new GridBagConstraints();
		gc.insets = new Insets(6, 6, 6, 6);
		gc.fill = GridBagConstraints.HORIZONTAL;

		JLabel hello = new JLabel("Logged in as: " + studentName + " (" + studentId + "), Room " + room);
		gc.gridx = 0; gc.gridy = 0; gc.weightx = 1.0;
		top.add(hello, gc);

		JButton logoutBtn = new JButton("Logout");
		logoutBtn.addActionListener(e -> onLogout.run());
		gc.gridx = 1; gc.gridy = 0; gc.weightx = 0.0;
		top.add(logoutBtn, gc);

		// Form
		JLabel catLbl = new JLabel("Category");
		categoryCombo = new JComboBox<>(new String[]{"Electrical", "Plumbing", "Internet/WiFi", "Mess", "Cleanliness", "Other"});
		JLabel titleLbl = new JLabel("Title");
		titleField = new JTextField();
		JLabel descLbl = new JLabel("Description");
		descArea = new JTextArea(4, 40);
		descArea.setLineWrap(true);
		descArea.setWrapStyleWord(true);

		gc.gridy = 1; gc.gridx = 0; gc.weightx = 0.0; top.add(catLbl, gc);
		gc.gridx = 1; gc.weightx = 1.0; top.add(categoryCombo, gc);
		gc.gridy = 2; gc.gridx = 0; gc.weightx = 0.0; top.add(titleLbl, gc);
		gc.gridx = 1; gc.weightx = 1.0; top.add(titleField, gc);
		gc.gridy = 3; gc.gridx = 0; gc.weightx = 0.0; top.add(descLbl, gc);
		gc.gridx = 1; gc.weightx = 1.0; top.add(new JScrollPane(descArea), gc);

		JButton submitBtn = new JButton("Submit Complaint");
		// no extra indentation
		submitBtn.addActionListener(e -> submitComplaint());
		gc.gridy = 4; gc.gridx = 1;
		top.add(submitBtn, gc);

		add(top, BorderLayout.NORTH);

		// Table
		tableModel = new ComplaintTableModel();
		JTable table = new JTable(tableModel);
		add(new JScrollPane(table), BorderLayout.CENTER);

		reloadTable();
	}

	public void loadStudentContext(String studentId, String studentName, String room) {
		this.studentId = studentId;
		this.studentName = studentName;
		this.room = room;
		reloadTable();
	}

	private void submitComplaint() {
		String category = (String) categoryCombo.getSelectedItem();
		String title = titleField.getText().trim();
		String desc = descArea.getText().trim();
		if (title.isEmpty() || desc.isEmpty()) {
			javax.swing.JOptionPane.showMessageDialog(this, "Please fill title and description", "Validation", javax.swing.JOptionPane.WARNING_MESSAGE);
			return;
		}
		store.addComplaint(new Complaint(studentId, studentName, room, category, title, desc));
		titleField.setText("");
		descArea.setText("");
		reloadTable();
	}

	private void reloadTable() {
		List<Complaint> mine = store.getComplaintsByStudent(studentId);
		tableModel.setRows(mine);
	}
}


