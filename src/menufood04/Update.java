package menufood04;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Update {
    private JFrame mainFrame;
    private JLabel headerLabel;
    private JPanel controlPanel;
    private JTextField nameField, priceField, quantityField;

    Update() {
        prepareGUI();
        showUpdateForm();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Update Item");
        mainFrame.setSize(400, 250);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.getContentPane().setBackground(Color.lightGray);
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                mainFrame.setVisible(false);
            }
        });

        headerLabel = new JLabel("Update Food Item", JLabel.CENTER);
        headerLabel.setFont(new Font(null, Font.BOLD, 24));

        controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(4, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainFrame.add(headerLabel, BorderLayout.NORTH);
        mainFrame.add(controlPanel, BorderLayout.CENTER);

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void showUpdateForm() {
        JLabel nameLabel = new JLabel("Food Name:");
        nameField = new JTextField();

        JLabel priceLabel = new JLabel("New Price:");
        priceField = new JTextField();

        JLabel quantityLabel = new JLabel("New Quantity:");
        quantityField = new JTextField();

        JButton updateButton = new JButton("Update Item");

        updateButton.addActionListener(e -> {
            String name = nameField.getText();
            String priceText = priceField.getText();
            String quantityText = quantityField.getText();

            if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Please fill in all fields.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    double price = Double.parseDouble(priceText);
                    int quantity = Integer.parseInt(quantityText);

                    DBConnection db = new DBConnection();
                    Connection con = db.mkDataBase();

                    if (con != null) {
                        String sql = "UPDATE restaurantei.food SET f_prize = ?, f_quantity = ? WHERE f_name = ?";
                        PreparedStatement pst = con.prepareStatement(sql);

                        pst.setDouble(1, price);
                        pst.setInt(2, quantity);
                        pst.setString(3, name);

                        int rowsAffected = pst.executeUpdate();

                        if (rowsAffected > 0) {
                            JOptionPane.showMessageDialog(mainFrame, "Successfully updated '" + name + "'");
                            mainFrame.setVisible(false);
                        } else {
                            JOptionPane.showMessageDialog(mainFrame, "Food item '" + name + "' not found.",
                                    "Update Failed", JOptionPane.ERROR_MESSAGE);
                        }
                        pst.close();
                        con.close();
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(Update.class.getName()).log(Level.SEVERE, "SQL Error", ex);
                    JOptionPane.showMessageDialog(mainFrame, "Database error during update.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(mainFrame, "Please enter valid numbers for price and quantity.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        controlPanel.add(nameLabel);
        controlPanel.add(nameField);
        controlPanel.add(priceLabel);
        controlPanel.add(priceField);
        controlPanel.add(quantityLabel);
        controlPanel.add(quantityField);
        controlPanel.add(new JLabel());
        controlPanel.add(updateButton);
    }
}