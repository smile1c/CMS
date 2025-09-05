package menufood04;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Addfood {
    private JFrame mainFrame;
    private JLabel headerLabel;
    private JPanel controlPanel;
    private JTextField nameField, priceField, quantityField;

    Addfood() {
        prepareGUI();
        showAddForm();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Add New Item");
        mainFrame.setSize(400, 250);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.getContentPane().setBackground(Color.lightGray);
        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                mainFrame.setVisible(false);
            }
        });

        headerLabel = new JLabel("Add New Food Item", JLabel.CENTER);
        headerLabel.setFont(new Font(null, Font.BOLD, 24));

        controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(4, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainFrame.add(headerLabel, BorderLayout.NORTH);
        mainFrame.add(controlPanel, BorderLayout.CENTER);

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void showAddForm() {
        JLabel nameLabel = new JLabel("Food Name:");
        nameField = new JTextField();

        JLabel priceLabel = new JLabel("Price:");
        priceField = new JTextField();

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityField = new JTextField();

        JButton addButton = new JButton("Add Item");

        addButton.addActionListener(e -> {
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
                        String sql = "INSERT INTO restaurantei.food (f_name, f_prize, f_quantity) VALUES (?, ?, ?)";
                        PreparedStatement pst = con.prepareStatement(sql);

                        pst.setString(1, name);
                        pst.setDouble(2, price);
                        pst.setInt(3, quantity);

                        pst.executeUpdate();
                        JOptionPane.showMessageDialog(mainFrame, "Successfully added '" + name + "'");
                        mainFrame.setVisible(false);
                        pst.close();
                        con.close();
                    }
                } catch (SQLException ex) {
                    if (ex.getErrorCode() == 1062) {
                        JOptionPane.showMessageDialog(mainFrame, "Food item '" + name + "' already exists.",
                                "Add Failed", JOptionPane.ERROR_MESSAGE);
                    } else {
                        Logger.getLogger(Addfood.class.getName()).log(Level.SEVERE, "SQL Error", ex);
                        JOptionPane.showMessageDialog(mainFrame, "Database error during insertion.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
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
        controlPanel.add(addButton);
    }
}