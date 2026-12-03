package gui.student;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JPanel {

    public StudentDashboard() {

        setLayout(new BorderLayout(15, 15));

        // Welcome Message
        JLabel title = new JLabel("Welcome to Student Dashboard");

        title.setFont(new Font("Arial", Font.BOLD, 26));

        add(title, BorderLayout.NORTH);

        // Dashboard Cards
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 15, 15));

        JPanel coursesCard = new JPanel();
        coursesCard.add(new JLabel("Available Courses"));

        JPanel registeredCard = new JPanel();
        registeredCard.add(new JLabel("My Registered Courses"));

        JPanel scheduleCard = new JPanel();
        scheduleCard.add(new JLabel("My Schedule"));

        JPanel profileCard = new JPanel();
        profileCard.add(new JLabel("My Profile"));

        cardsPanel.add(coursesCard);
        cardsPanel.add(registeredCard);
        cardsPanel.add(scheduleCard);
        cardsPanel.add(profileCard);

        add(cardsPanel, BorderLayout.CENTER);
    }
}