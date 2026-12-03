package gui.student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashSet;

public class AvailableCoursesPanel extends JPanel {

    DefaultTableModel tableModel;
    JTable coursesTable;

    HashSet<String> registeredSections = new HashSet<>();

    public AvailableCoursesPanel() {

        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("Available Courses");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Course ID",
                "Course Name",
                "Section ID",
                "Lecturer",
                "Schedule",
                "Available Seats"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(tableModel);

        tableModel.addRow(new Object[]{
                "CS101", "Programming", "S01",
                "Ahmed Ali", "Sunday 10 AM", 5
        });

        tableModel.addRow(new Object[]{
                "CS102", "Database", "S02",
                "Mohamed Hassan", "Monday 12 PM", 3
        });

        tableModel.addRow(new Object[]{
                "CS103", "Networking", "S03",
                "Omar Khaled", "Tuesday 9 AM", 0
        });

        add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        // Register Button
        JButton registerButton = new JButton("Register");

        add(registerButton, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> {

            int row = coursesTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a section first.");
                return;
            }

            String sectionID = tableModel.getValueAt(row, 2).toString();

            int availableSeats = Integer.parseInt(
                    tableModel.getValueAt(row, 5).toString()
            );

            if (registeredSections.contains(sectionID)) {
                JOptionPane.showMessageDialog(this,
                        "You are already registered in this section.");
            }

            else if (availableSeats <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Sorry, this section is full.");
            }

            else {
                registeredSections.add(sectionID);

                tableModel.setValueAt(
                        availableSeats - 1, row, 5
                );

                JOptionPane.showMessageDialog(this,
                        "Registration successful!");
            }
        });
    }
}