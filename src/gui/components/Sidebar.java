package gui.components;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    private static final Color SIDEBAR_BG = new Color(23, 37, 84);

    private final JPanel linksPanel;
    private Consumer<String> navigationListener;
    private Runnable logoutListener;

    public Sidebar(String title) {
        setPreferredSize(new Dimension(230, 750));
        setBackground(SIDEBAR_BG);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 16, 30, 10));
        add(titleLabel, BorderLayout.NORTH);

        linksPanel = new JPanel();
        linksPanel.setBackground(SIDEBAR_BG);
        linksPanel.setLayout(new BoxLayout(linksPanel, BoxLayout.Y_AXIS));
        add(linksPanel, BorderLayout.CENTER);

        JButton logout = createNavButton("Logout");
        logout.addActionListener(e -> {
            if (logoutListener != null) {
                logoutListener.run();
            }
        });

        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(SIDEBAR_BG);
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 16, 0));
        footerPanel.add(logout);
        add(footerPanel, BorderLayout.SOUTH);
    }

    public void addLink(String name) {
        JButton button = createNavButton(name);
        button.addActionListener(e -> {
            if (navigationListener != null) {
                navigationListener.accept(name);
            }
        });
        linksPanel.add(button);
        linksPanel.revalidate();
        linksPanel.repaint();
    }

    private JButton createNavButton(String item) {
        JButton button = new JButton(item);
        button.setMaximumSize(new Dimension(230, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR_BG);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }

    public void setNavigationListener(Consumer<String> listener) {
        this.navigationListener = listener;
    }

    public void setLogoutListener(Runnable listener) {
        this.logoutListener = listener;
    }
}