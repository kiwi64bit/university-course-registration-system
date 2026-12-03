package main;
import gui.lecturer.EnrolledStudentsPanel;
import javax.swing.*;

public class TestStudent {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Student Test");

        frame.setSize(900, 600);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(new EnrolledStudentsPanel());

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }
}