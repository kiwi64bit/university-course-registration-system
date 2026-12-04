package gui.student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MyRegisteredCoursesPanel extends JPanel {

    DefaultTableModel tableModel;
    JTable coursesTable;

    public MyRegisteredCoursesPanel() {

        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("My Registered Courses");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Course ID",
                "Course Name",
                "Section ID",
                "Lecturer",
                "Schedule"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        coursesTable = new JTable(tableModel);

        // Sample Data
        tableModel.addRow(new Object[]{
                "CS101", "Programming", "S01",
                "Ahmed Ali", "Sunday 10 AM"
        });

        tableModel.addRow(new Object[]{
                "CS102", "Database", "S02",
                "Mohamed Hassan", "Monday 12 PM"
        });

        add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        // Withdraw Button
        JButton withdrawButton = new JButton("Withdraw");

        add(withdrawButton, BorderLayout.SOUTH);

        withdrawButton.addActionListener(e -> {

            int row = coursesTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a course first.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to withdraw?",
                    "Confirm Withdrawal",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                tableModel.removeRow(row);

                JOptionPane.showMessageDialog(this,
                        "Course withdrawn successfully!");
            }
        });
    }
}