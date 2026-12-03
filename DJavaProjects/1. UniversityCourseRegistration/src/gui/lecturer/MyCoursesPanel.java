package gui.lecturer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class MyCoursesPanel extends JPanel {

    DefaultTableModel tableModel;
    JTable coursesTable;
    JTextField searchField;

    public MyCoursesPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Title
        JLabel title = new JLabel("My Courses");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        add(title, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search Course:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        // Table
        String[] columns = {
                "Course ID",
                "Course Name",
                "Credit Hours",
                "Department",
                "Sections"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(tableModel);

        tableModel.addRow(new Object[]{
                "CS101", "Programming", 3, "Computer Science", 2
        });

        tableModel.addRow(new Object[]{
                "CS102", "Database", 3, "Information Systems", 2
        });

        tableModel.addRow(new Object[]{
                "CS103", "Networking", 4, "Information Technology", 1
        });

        JScrollPane scrollPane = new JScrollPane(coursesTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Search Action
        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        coursesTable.setRowSorter(sorter);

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