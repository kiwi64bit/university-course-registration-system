package gui.components;

import javax.swing.*;
import java.awt.*;

public class Header extends JPanel {

    private JLabel pageTitle;
    private JLabel username;
    private JLabel role;
    private JLabel profile;

    public Header() {

        setPreferredSize(new Dimension(970, 75));
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // Page Title
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Arial", Font.ITALIC, 22));
        pageTitle.setForeground(new Color(30, 41, 59));

        pageTitle.setBorder(
                BorderFactory.createEmptyBorder(0, 30, 0, 0)
        );

        add(pageTitle, BorderLayout.WEST);

        // User Information
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        userPanel.setBackground(Color.WHITE);

        username = new JLabel("Ahmed");
        username.setFont(new Font("Arial", Font.BOLD, 14));

        role = new JLabel("Administrator");
        role.setFont(new Font("Arial", Font.PLAIN, 12));
        role.setForeground(Color.GRAY);

        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setBackground(Color.WHITE);

        userInfo.add(username);
        userInfo.add(role);

        profile = new JLabel("A");
        profile.setPreferredSize(new Dimension(35, 35));
        profile.setHorizontalAlignment(SwingConstants.CENTER);
        profile.setOpaque(true);
        profile.setBackground(new Color(219, 234, 254));
        profile.setForeground(new Color(37, 99, 235));
        profile.setFont(new Font("Arial", Font.BOLD, 16));

        userPanel.add(userInfo);
        userPanel.add(profile);

        add(userPanel, BorderLayout.EAST);
    }

    public void setPageTitle(String title) {
        pageTitle.setText(title);
    }

    public void setUserInfo(String name, String userRole) {

        username.setText(name);
        role.setText(userRole);

        profile.setText(name.substring(0, 1).toUpperCase());
    }
}