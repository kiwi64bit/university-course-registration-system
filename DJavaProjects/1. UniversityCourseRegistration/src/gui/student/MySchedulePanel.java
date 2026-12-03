package gui.student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MySchedulePanel extends JPanel {

    public MySchedulePanel() {

        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("My Weekly Schedule");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);

        // Table Columns
        String[] columns = {
                "Course Name",
                "Lecturer",
                "Day",
                "Start Time",
                "End Time",
                "Room"
        };

        DefaultTableModel tableModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        JTable scheduleTable = new JTable(tableModel);

        // Sample Data
        tableModel.addRow(new Object[]{
                "Programming",
                "Ahmed Ali",
                "Sunday",
                "10:00 AM",
                "12:00 PM",
                "Room 101"
        });

        tableModel.addRow(new Object[]{
                "Database",
                "Mohamed Hassan",
                "Monday",
                "12:00 PM",
                "02:00 PM",
                "Room 202"
        });

        tableModel.addRow(new Object[]{
                "Networking",
                "Omar Khaled",
                "Tuesday",
                "09:00 AM",
                "11:00 AM",
                "Room 303"
        });

        tableModel.addRow(new Object[]{
                "Java",
                "Ahmed Ali",
                "Wednesday",
                "11:00 AM",
                "01:00 PM",
                "Room 104"
        });

        add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
    }
}