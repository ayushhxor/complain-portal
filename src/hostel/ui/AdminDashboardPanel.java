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
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AdminDashboardPanel extends JPanel {
	private final InMemoryStore store;
	private final Runnable onLogout;
	private final ComplaintTableModel tableModel;

	private final JComboBox<String> statusFilter;
	private final JTextField searchField;

	public AdminDashboardPanel(Runnable onLogout) {
		this.store = InMemoryStore.getInstance();
		this.onLogout = onLogout;

		setLayout(new BorderLayout(12, 12));
		setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

		JPanel top = new JPanel(new GridBagLayout());
		GridBagConstraints gc = new GridBagConstraints();
		gc.insets = new Insets(6, 6, 6, 6);
		gc.fill = GridBagConstraints.HORIZONTAL;

		JLabel title = new JLabel("Admin Dashboard");
		gc.gridx = 0; gc.gridy = 0; gc.weightx = 1.0;
		top.add(title, gc);

		JButton logoutBtn = new JButton("Logout");
		logoutBtn.addActionListener(e -> onLogout.run());
		gc.gridx = 1; gc.gridy = 0; gc.weightx = 0.0;
		top.add(logoutBtn, gc);

		statusFilter = new JComboBox<>(new String[]{"All", "OPEN", "IN_PROGRESS", "RESOLVED"});
		searchField = new JTextField();
		JButton refreshBtn = new JButton("Refresh");
		refreshBtn.addActionListener(e -> refreshData());

		gc.gridy = 1; gc.gridx = 0; gc.weightx = 0.0; top.add(new JLabel("Status"), gc);
		gc.gridx = 1; gc.weightx = 0.0; top.add(statusFilter, gc);
		gc.gridy = 2; gc.gridx = 0; gc.weightx = 0.0; top.add(new JLabel("Search (title/name/id)"), gc);
		gc.gridx = 1; gc.weightx = 1.0; top.add(searchField, gc);
		gc.gridy = 3; gc.gridx = 1; gc.weightx = 0.0; top.add(refreshBtn, gc);

		add(top, BorderLayout.NORTH);

		tableModel = new ComplaintTableModel();
		JTable table = new JTable(tableModel);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel actions = new JPanel();
		JButton markInProgress = new JButton("Mark In-Progress");
		JButton markResolved = new JButton("Mark Resolved");
		JButton markOpen = new JButton("Reopen");
		markInProgress.addActionListener(e -> updateSelectedStatus(table, Complaint.Status.IN_PROGRESS));
		markResolved.addActionListener(e -> updateSelectedStatus(table, Complaint.Status.RESOLVED));
		markOpen.addActionListener(e -> updateSelectedStatus(table, Complaint.Status.OPEN));
		actions.add(markOpen);
		actions.add(markInProgress);
		actions.add(markResolved);
		add(actions, BorderLayout.SOUTH);

		refreshData();
	}

	public void refreshData() {
		List<Complaint> all = store.getAllComplaints();
		String status = (String) statusFilter.getSelectedItem();
		String q = searchField.getText().trim().toLowerCase(Locale.ROOT);

		List<Complaint> filtered = all.stream().filter(c -> {
			boolean ok = true;
			if (!"All".equals(status)) {
				ok = c.getStatus().name().equals(status);
			}
			if (!q.isEmpty()) {
				boolean matches = String.valueOf(c.getId()).contains(q)
					|| c.getTitle().toLowerCase(Locale.ROOT).contains(q)
					|| c.getStudentName().toLowerCase(Locale.ROOT).contains(q)
					|| c.getStudentId().toLowerCase(Locale.ROOT).contains(q)
					|| c.getRoom().toLowerCase(Locale.ROOT).contains(q);
				ok = ok && matches;
			}
			return ok;
		}).collect(Collectors.toList());
		tableModel.setRows(filtered);
	}

	private void updateSelectedStatus(JTable table, Complaint.Status status) {
		int row = table.getSelectedRow();
		if (row < 0) {
			javax.swing.JOptionPane.showMessageDialog(this, "Please select a complaint row first.", "No Selection", javax.swing.JOptionPane.WARNING_MESSAGE);
			return;
		}
		Complaint selected = tableModel.getAt(row);
		store.updateStatus(selected.getId(), status);
		refreshData();
	}
}


