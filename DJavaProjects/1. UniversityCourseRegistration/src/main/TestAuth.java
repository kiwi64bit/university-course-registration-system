package main;

import gui.auth.LoginPanel;
import javax.swing.*;

public class TestAuth {

    public static void main(String[] args) {

        JFrame frame = new JFrame("University Login");

        frame.setSize(600, 650);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new LoginPanel());

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }
}
