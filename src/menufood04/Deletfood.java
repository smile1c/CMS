package menufood04;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Deletfood {
    private JFrame mainFrame;
    private JLabel headerLabel;
    private JPanel controlPanel;
    private JTextField nameField;

    Deletfood() {
        prepareGUI();
        showDeleteForm();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Delete Item");
        mainFrame.setSize(400, 200);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.getContentPane().setBackground(Color.lightGray);
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                mainFrame.setVisible(false);
            }
        });

        headerLabel = new JLabel("Delete Food Item", JLabel.CENTER);
        headerLabel.setFont(new Font(null, Font.BOLD, 24));

        controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(2, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainFrame.add(headerLabel, BorderLayout.NORTH);
        mainFrame.add(controlPanel, BorderLayout.CENTER);

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void showDeleteForm() {
        JLabel nameLabel = new JLabel("Food Name:");
        nameField = new JTextField();

        JButton deleteButton = new JButton("Delete Item");

        deleteButton.addActionListener(e -> {
            String name = nameField.getText();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Please enter a food name.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    DBConnection db = new DBConnection();
                    Connection con = db.mkDataBase();

                    if (con != null) {
                        String sql = "DELETE FROM restaurantei.food WHERE f_name = ?";
                        PreparedStatement pst = con.prepareStatement(sql);
                        pst.setString(1, name);

                        int rowsAffected = pst.executeUpdate();

                        if (rowsAffected > 0) {
                            JOptionPane.showMessageDialog(mainFrame, "Successfully deleted '" + name + "'");
                            mainFrame.setVisible(false);
                        } else {
                            JOptionPane.showMessageDialog(mainFrame, "Food item '" + name + "' not found.",
                                    "Delete Failed", JOptionPane.ERROR_MESSAGE);
                        }
                        pst.close();
                        con.close();
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(Deletfood.class.getName()).log(Level.SEVERE, "SQL Error", ex);
                    JOptionPane.showMessageDialog(mainFrame, "Database error during deletion.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        controlPanel.add(nameLabel);
        controlPanel.add(nameField);
        controlPanel.add(new JLabel());
        controlPanel.add(deleteButton);
    }
}