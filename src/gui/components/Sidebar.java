package gui.components;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    private Consumer<String> navigationListener;
    private Runnable logoutListener;

    public Sidebar() {
        setPreferredSize(new Dimension(230, 750));
        setBackground(new Color(23, 37, 84));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("UNIVERSITY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 10));
        add(title);

        String[] menuItems = {
                "Dashboard", "Students", "Lecturers", "Courses", "Sections", "Reports"
        };

        for (String item : menuItems) {
            JButton button = createButton(item);
            add(button);
        }

        add(Box.createVerticalGlue());

        JButton logout = createButton("Logout");
        logout.addActionListener(e -> {
            if (logoutListener != null) {
                logoutListener.run();
            }
        });
        add(logout);
    }

    private JButton createButton(String item) {
        JButton button = new JButton(item);
        button.setMaximumSize(new Dimension(230, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(23, 37, 84));
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.addActionListener(e -> {
            if (navigationListener != null) {
                navigationListener.accept(item);
            }
        });
        return button;
    }

    public void setNavigationListener(Consumer<String> listener) {
        this.navigationListener = listener;
    }

    public void setLogoutListener(Runnable listener) {
        this.logoutListener = listener;
    }
}