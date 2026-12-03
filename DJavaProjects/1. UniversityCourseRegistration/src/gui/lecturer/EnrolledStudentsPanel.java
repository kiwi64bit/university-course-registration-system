package gui.lecturer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EnrolledStudentsPanel extends JPanel {

    DefaultTableModel tableModel;
    JTable studentsTable;
    JComboBox<String> sectionCombo;
    JLabel countLabel;

    public EnrolledStudentsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Title
        JLabel title = new JLabel("Enrolled Students");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        add(title, BorderLayout.NORTH);

        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        sectionCombo = new JComboBox<>(new String[]{
                "S01 - Programming",
                "S02 - Database",
                "S03 - Networking"
        });

        countLabel = new JLabel("Enrolled Students: 0");

        topPanel.add(new JLabel("Select Section:"));
        topPanel.add(sectionCombo);
        topPanel.add(countLabel);

        // Table
        String[] columns = {
                "Student ID",
                "Full Name",
                "Email",
                "Department"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(tableModel);

        add(topPanel, BorderLayout.BEFORE_FIRST_LINE);
        add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        // Load Students
        loadStudents("S01");

        // Section Selection
        sectionCombo.addActionListener(e -> {

            int selected = sectionCombo.getSelectedIndex();

            if (selected == 0) {
                loadStudents("S01");
            } else if (selected == 1) {
                loadStudents("S02");
            } else {
                loadStudents("S03");
            }
        });
    }

    private void loadStudents(String sectionID) {

        tableModel.setRowCount(0);

        if (sectionID.equals("S01")) {

            tableModel.addRow(new Object[]{
                    "1001", "Ahmed Ali", "ahmed@email.com", "CS"
            });

            tableModel.addRow(new Object[]{
                    "1002", "Mohamed Hassan", "mohamed@email.com", "IT"
            });

            tableModel.addRow(new Object[]{
                    "1003", "Omar Khaled", "omar@email.com", "IS"
            });

        } else if (sectionID.equals("S02")) {

            tableModel.addRow(new Object[]{
                    "1004", "Ali Mostafa", "ali@email.com", "CS"
            });

            tableModel.addRow(new Object[]{
                    "1005", "Mahmoud Samir", "mahmoud@email.com", "IT"
            });

        } else if (sectionID.equals("S03")) {

            tableModel.addRow(new Object[]{
                    "1006", "Youssef Ahmed", "youssef@email.com", "IS"
            });
        }

        countLabel.setText(
                "Enrolled Students: " + tableModel.getRowCount()
        );
    }
}