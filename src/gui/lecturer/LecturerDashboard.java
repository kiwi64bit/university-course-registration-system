package gui.lecturer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LecturerDashboard extends JPanel {

    public LecturerDashboard() {

        setLayout(new BorderLayout(15, 20));

        setBackground(new Color(245, 247, 251));
        setBorder(new EmptyBorder(30, 35, 30, 35));

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);

        JLabel title = new JLabel("Lecturer Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Welcome to your academic workspace");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Dashboard Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createCard("My Courses", "3", "Assigned Courses"));
        cardsPanel.add(createCard("My Sections", "5", "Teaching Sections"));
        cardsPanel.add(createCard("Students", "120", "Total Enrolled Students"));

        add(cardsPanel, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, String number, String description) {

        JPanel card = new JPanel(new GridLayout(3, 1, 5, 5));

        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(65, 75, 95));

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Arial", Font.BOLD, 30));
        numberLabel.setForeground(new Color(65, 105, 180));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descriptionLabel.setForeground(Color.GRAY);

        card.add(titleLabel);
        card.add(numberLabel);
        card.add(descriptionLabel);

        return card;
    }
}