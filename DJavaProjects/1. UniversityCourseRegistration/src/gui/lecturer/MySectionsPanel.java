package gui.lecturer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class MySectionsPanel extends JPanel {

    DefaultTableModel tableModel;
    JTable sectionsTable;
    JTextField searchField;

    public MySectionsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Title
        JLabel title = new JLabel("My Sections");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        add(title, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search Section:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // Table
        String[] columns = {
                "Section ID",
                "Course Name",
                "Room",
                "Schedule",
                "Maximum Capacity",
                "Enrolled Students"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sectionsTable = new JTable(tableModel);

        // Sample Data
        tableModel.addRow(new Object[]{
                "S01", "Programming", "Room 101",
                "Sunday 10 AM", 40, 32
        });

        tableModel.addRow(new Object[]{
                "S02", "Database", "Room 202",
                "Monday 12 PM", 35, 28
        });

        tableModel.addRow(new Object[]{
                "S03", "Networking", "Room 303",
                "Tuesday 9 AM", 30, 30
        });

        JScrollPane scrollPane = new JScrollPane(sectionsTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Search
        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        sectionsTable.setRowSorter(sorter);

        searchButton.addActionListener(e -> {

            String text = searchField.getText().trim();

            if (text.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(text)
                        )
                );
            }
        });
    }
}