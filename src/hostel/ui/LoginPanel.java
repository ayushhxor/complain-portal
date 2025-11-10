package hostel.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
	private final Consumer3<String, String, String> onStudentSuccess;
	private final Runnable onAdminSuccess;

	private final JComboBox<String> roleCombo;
	private final JTextField studentIdField;
	private final JPasswordField studentPasswordField;
	private final JTextField studentNameField;
	private final JTextField roomField;

	private final JTextField adminUserField;
	private final JPasswordField adminPasswordField;

	public LoginPanel(Consumer3<String, String, String> onStudentSuccess, Runnable onAdminSuccess) {
		this.onStudentSuccess = onStudentSuccess;
		this.onAdminSuccess = onAdminSuccess;
		setLayout(new GridBagLayout());
		setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

		GridBagConstraints gc = new GridBagConstraints();
		gc.insets = new Insets(8, 8, 8, 8);
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.anchor = GridBagConstraints.CENTER;

		JLabel title = new JLabel("Hostel Complaint Portal - DES Pune University");
		title.setHorizontalAlignment(SwingConstants.CENTER);
		gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2; gc.weightx = 1.0;
		add(title, gc);

		roleCombo = new JComboBox<>(new String[]{"Student", "Admin"});
		gc.gridy = 1; gc.gridwidth = 2;
		add(roleCombo, gc);

		// Student fields
		JLabel sidLbl = new JLabel("Student ID:");
		studentIdField = new JTextField();
		JLabel spwLbl = new JLabel("Password:");
		studentPasswordField = new JPasswordField();
		JLabel snameLbl = new JLabel("Name:");
		studentNameField = new JTextField();
		JLabel roomLbl = new JLabel("Room:");
		roomField = new JTextField();

		// Admin fields
		JLabel auserLbl = new JLabel("Admin Username:");
		adminUserField = new JTextField();
		JLabel apwLbl = new JLabel("Admin Password:");
		adminPasswordField = new JPasswordField();

		gc.gridwidth = 1;
		gc.gridy = 2; gc.gridx = 0; add(sidLbl, gc);
		gc.gridx = 1; add(studentIdField, gc);
		gc.gridy = 3; gc.gridx = 0; add(spwLbl, gc);
		gc.gridx = 1; add(studentPasswordField, gc);
		gc.gridy = 4; gc.gridx = 0; add(snameLbl, gc);
		gc.gridx = 1; add(studentNameField, gc);
		gc.gridy = 5; gc.gridx = 0; add(roomLbl, gc);
		gc.gridx = 1; add(roomField, gc);

		gc.gridy = 6; gc.gridx = 0; add(auserLbl, gc);
		gc.gridx = 1; add(adminUserField, gc);
		gc.gridy = 7; gc.gridx = 0; add(apwLbl, gc);
		gc.gridx = 1; add(adminPasswordField, gc);

		JButton loginBtn = new JButton("Login");
		loginBtn.addActionListener(e -> doLogin());
		gc.gridy = 8; gc.gridx = 0; gc.gridwidth = 2;
		add(loginBtn, gc);

		roleCombo.addActionListener(e -> updateFieldVisibility());
		updateFieldVisibility();
	}

	private void updateFieldVisibility() {
		boolean student = roleCombo.getSelectedIndex() == 0;
		studentIdField.setEnabled(student);
		studentPasswordField.setEnabled(student);
		studentNameField.setEnabled(student);
		roomField.setEnabled(student);

		adminUserField.setEnabled(!student);
		adminPasswordField.setEnabled(!student);
	}

	private void doLogin() {
		if (roleCombo.getSelectedIndex() == 0) {
			String sid = studentIdField.getText().trim();
			String spw = new String(studentPasswordField.getPassword());
			String sname = studentNameField.getText().trim();
			String room = roomField.getText().trim();
			// Simple auth rule: password must be "student"
			if (!sid.isEmpty() && !sname.isEmpty() && !room.isEmpty() && "student".equals(spw)) {
				onStudentSuccess.accept(sid, sname, room);
			} else {
				javax.swing.JOptionPane.showMessageDialog(this, "Invalid student credentials.\nPassword must be: student", "Login Failed", javax.swing.JOptionPane.ERROR_MESSAGE);
			}
		} else {
			String user = adminUserField.getText().trim();
			String pw = new String(adminPasswordField.getPassword());
			if ("admin".equals(user) && "admin".equals(pw)) {
				onAdminSuccess.run();
			} else {
				javax.swing.JOptionPane.showMessageDialog(this, "Invalid admin credentials.\nUse admin / admin", "Login Failed", javax.swing.JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	@FunctionalInterface
	public interface Consumer3<A, B, C> {
		void accept(A a, B b, C c);
	}
}


