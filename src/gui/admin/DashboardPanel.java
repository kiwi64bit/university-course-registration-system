package gui.admin;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    public DashboardPanel() {

        setLayout(new BorderLayout(20, 20));

        setBackground(new Color(245, 247, 250));

        setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JPanel welcomePanel = new JPanel();

        welcomePanel.setLayout(new BoxLayout(
                welcomePanel, BoxLayout.Y_AXIS
        ));

        welcomePanel.setBackground(
                new Color(245, 247, 250)
        );

        JLabel welcome = new JLabel("Welcome Back, Ahmed!");

        welcome.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        welcome.setForeground(
                new Color(30, 41, 59)
        );

        JLabel subtitle = new JLabel(
                "Here's what's happening in your university today."
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subtitle.setForeground(Color.GRAY);

        welcomePanel.add(welcome);
        welcomePanel.add(Box.createVerticalStrut(10));
        welcomePanel.add(subtitle);

        add(welcomePanel, BorderLayout.NORTH);


        // Statistics Cards

        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 4, 20, 20)
        );

        cardsPanel.setBackground(
                new Color(245, 247, 250)
        );

        cardsPanel.add(createCard("Total Students", "—"));
        cardsPanel.add(createCard("Total Lecturers", "—"));
        cardsPanel.add(createCard("Total Courses", "—"));
        cardsPanel.add(createCard("Total Sections", "—"));

        add(cardsPanel, BorderLayout.CENTER);


        // Quick Actions

        JPanel actionsPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        actionsPanel.setBackground(
                new Color(245, 247, 250)
        );

        JLabel actionsTitle = new JLabel("Quick Actions");

        actionsTitle.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        actionsPanel.add(actionsTitle);

        String[] actions = {
                "Manage Students",
                "Manage Courses",
                "Manage Lecturers",
                "Manage Sections"
        };

        for (String action : actions) {

            JButton button = new JButton(action);

            button.setBackground(new Color(8, 45, 115));

            button.setForeground(Color.WHITE);

            button.setFocusPainted(false);

            button.setFont(
                    new Font("Arial", Font.BOLD, 12)
            );

            actionsPanel.add(button);

        }

        add(actionsPanel, BorderLayout.SOUTH);

    }


    // Create Statistics Card

    private JPanel createCard(String title, String value) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(
                card, BoxLayout.Y_AXIS
        ));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 30)
        );

        valueLabel.setForeground(
                new Color(8, 45, 115)
        );

        card.add(titleLabel);

        card.add(Box.createVerticalStrut(15));

        card.add(valueLabel);

        return card;

    }

}