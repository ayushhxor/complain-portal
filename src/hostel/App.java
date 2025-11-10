package hostel;

import hostel.ui.LoginPanel;
import hostel.ui.AdminDashboardPanel;
import hostel.ui.StudentDashboardPanel;
import hostel.store.InMemoryStore;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Dimension;

public class App extends JFrame {
	private final CardLayout cardLayout;
	private final JPanel rootPanel;

	public static final String CARD_LOGIN = "login";
	public static final String CARD_STUDENT = "student";
	public static final String CARD_ADMIN = "admin";

	private StudentDashboardPanel studentDashboardPanel;
	private AdminDashboardPanel adminDashboardPanel;

	public App() {
		super("Hostel Complaint Portal - DES Pune University");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(960, 600));

		cardLayout = new CardLayout();
		rootPanel = new JPanel(cardLayout);

		LoginPanel loginPanel = new LoginPanel(
			this::onStudentAuthenticated,
			this::onAdminAuthenticated
		);

		rootPanel.add(loginPanel, CARD_LOGIN);

		getContentPane().add(rootPanel);
		cardLayout.show(rootPanel, CARD_LOGIN);
	}

	private void onStudentAuthenticated(String studentId, String studentName, String room) {
		if (studentDashboardPanel == null) {
			studentDashboardPanel = new StudentDashboardPanel(
				studentId,
				studentName,
				room,
				this::navigateToLogin
			);
			rootPanel.add(studentDashboardPanel, CARD_STUDENT);
		} else {
			studentDashboardPanel.loadStudentContext(studentId, studentName, room);
		}
		cardLayout.show(rootPanel, CARD_STUDENT);
	}

	private void onAdminAuthenticated() {
		if (adminDashboardPanel == null) {
			adminDashboardPanel = new AdminDashboardPanel(this::navigateToLogin);
			rootPanel.add(adminDashboardPanel, CARD_ADMIN);
		} else {
			adminDashboardPanel.refreshData();
		}
		cardLayout.show(rootPanel, CARD_ADMIN);
	}

	private void navigateToLogin() {
		cardLayout.show(rootPanel, CARD_LOGIN);
	}

	public static void main(String[] args) {
		// Initialize store (optional warm-up)
		InMemoryStore.getInstance();
		SwingUtilities.invokeLater(() -> {
			App app = new App();
			app.setLocationRelativeTo(null);
			app.setVisible(true);
		});
	}
}


