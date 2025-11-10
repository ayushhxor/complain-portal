package hostel.ui.components;

import hostel.model.Complaint;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ComplaintTableModel extends AbstractTableModel {
	private final String[] columns = new String[]{
		"ID", "Created", "Student ID", "Name", "Room", "Category", "Title", "Status"
	};

	private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final List<Complaint> rows = new ArrayList<>();

	public void setRows(List<Complaint> complaints) {
		rows.clear();
		rows.addAll(complaints);
		fireTableDataChanged();
	}

	public Complaint getAt(int row) {
		return rows.get(row);
	}

	@Override
	public int getRowCount() {
		return rows.size();
	}

	@Override
	public int getColumnCount() {
		return columns.length;
	}

	@Override
	public String getColumnName(int column) {
		return columns[column];
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Complaint c = rows.get(rowIndex);
		switch (columnIndex) {
			case 0: return c.getId();
			case 1: return c.getCreatedAt().format(fmt);
			case 2: return c.getStudentId();
			case 3: return c.getStudentName();
			case 4: return c.getRoom();
			case 5: return c.getCategory();
			case 6: return c.getTitle();
			case 7: return c.getStatus().name();
			default: return "";
		}
	}
}


