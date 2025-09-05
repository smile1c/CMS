package menufood04;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Bill {

    private JFrame mainFrame;
    private JComboBox<String> foodComboBox;
    private JSpinner quantitySpinner;
    private JTextArea billTextArea;
    private JButton addButton, printButton;
    private JLabel totalLabel;

    private ArrayList<BillItem> billItems;
    private double totalAmount;

    private static class BillItem {
        String name;
        int quantity;
        double price;
        double subtotal;

        BillItem(String name, int quantity, double price) {
            this.name = name;
            this.quantity = quantity;
            this.price = price;
            this.subtotal = price * quantity;
        }

        @Override
        public String toString() {
            return String.format("%-20s %-10d %-10.2f %-10.2f", name, quantity, price, subtotal);
        }
    }

    public Bill() {
        billItems = new ArrayList<>();
        totalAmount = 0.0;
        prepareGUI();
        loadFoodItems();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Billing");
        mainFrame.setSize(500, 600);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel titleLabel = new JLabel("Generate Bill", JLabel.CENTER);
        titleLabel.setFont(new Font(null, Font.BOLD, 24));

        JPanel inputPanel = new JPanel(new FlowLayout());
        foodComboBox = new JComboBox<>();
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        addButton = new JButton("Add to Bill");
        inputPanel.add(new JLabel("Select Food:"));
        inputPanel.add(foodComboBox);
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantitySpinner);
        inputPanel.add(addButton);

        billTextArea = new JTextArea(20, 40);
        billTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(billTextArea);

        totalLabel = new JLabel("Total: 0.00", JLabel.RIGHT);
        totalLabel.setFont(new Font(null, Font.BOLD, 16));

        printButton = new JButton("Process Bill");

        mainFrame.add(titleLabel, BorderLayout.NORTH);
        mainFrame.add(inputPanel, BorderLayout.NORTH);
        mainFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(totalLabel, BorderLayout.EAST);
        southPanel.add(printButton, BorderLayout.SOUTH);
        mainFrame.add(southPanel, BorderLayout.SOUTH);

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);

        addButton.addActionListener(e -> addToBill());
        printButton.addActionListener(e -> processBill());

        updateBillDisplay();
    }

    private void loadFoodItems() {
        foodComboBox.removeAllItems();
        try {
            DBConnection db = new DBConnection();
            Connection con = db.mkDataBase();
            if (con != null) {
                String sql = "SELECT f_name FROM restaurantei.food WHERE f_quantity > 0 ORDER BY f_name ASC";
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql);
                while (rs.next()) {
                    foodComboBox.addItem(rs.getString("f_name"));
                }
                rs.close();
                stmt.close();
                con.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(Bill.class.getName()).log(Level.SEVERE, "Failed to load food items.", ex);
            JOptionPane.showMessageDialog(mainFrame, "Failed to load food items from the database.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToBill() {
        String selectedFood = (String) foodComboBox.getSelectedItem();
        if (selectedFood == null) {
            JOptionPane.showMessageDialog(mainFrame, "Please select a food item.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();
        if (quantity <= 0) {
            JOptionPane.showMessageDialog(mainFrame, "Quantity must be greater than zero.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            DBConnection db = new DBConnection();
            Connection con = db.mkDataBase();
            if (con != null) {
                String sql = "SELECT f_prize, f_quantity FROM restaurantei.food WHERE f_name = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, selectedFood);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    double price = rs.getDouble("f_prize");
                    int availableStock = rs.getInt("f_quantity");

                    if (quantity > availableStock) {
                        JOptionPane.showMessageDialog(mainFrame,
                                "Not enough stock available for " + selectedFood + ". Available: " + availableStock,
                                "Stock Error", JOptionPane.ERROR_MESSAGE);
                        rs.close();
                        pst.close();
                        con.close();
                        return;
                    }

                    BillItem newItem = new BillItem(selectedFood, quantity, price);
                    billItems.add(newItem);
                    totalAmount += newItem.subtotal;
                    updateBillDisplay();
                }
                rs.close();
                pst.close();
                con.close();
            }
        } catch (SQLException ex) {
            Logger.getLogger(Bill.class.getName()).log(Level.SEVERE, "Failed to add item to bill.", ex);
            JOptionPane.showMessageDialog(mainFrame, "Database error while adding item.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBillDisplay() {
        StringBuilder billText = new StringBuilder();
        billText.append("=========================================\n");
        billText.append("                 AIUB Canteen Bill\n");
        billText.append("=========================================\n");
        billText.append(String.format("%-20s %-10s %-10s %-10s\n", "Item", "Qty", "Price", "Subtotal"));
        billText.append("-----------------------------------------\n");

        for (BillItem item : billItems) {
            billText.append(item.toString()).append("\n");
        }

        billText.append("-----------------------------------------\n");
        billText.append(String.format("%-40s %-10.2f\n", "Total:", totalAmount));
        billText.append("=========================================\n");
        billText.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

        billTextArea.setText(billText.toString());
        totalLabel.setText("Total: " + String.format("%.2f", totalAmount));
    }

    private void processBill() {
        if (billItems.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Bill is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        updateStock();

        JOptionPane.showMessageDialog(mainFrame, "Bill has been processed and stock updated.", "Success",
                JOptionPane.INFORMATION_MESSAGE);

        billItems.clear();
        totalAmount = 0.0;
        updateBillDisplay();
        loadFoodItems();
    }

    private void updateStock() {
        DBConnection db = new DBConnection();
        Connection con = db.mkDataBase();
        if (con != null) {
            try {
                String sql = "UPDATE restaurantei.food SET f_quantity = f_quantity - ? WHERE f_name = ?";
                PreparedStatement pst = con.prepareStatement(sql);

                for (BillItem item : billItems) {
                    pst.setInt(1, item.quantity);
                    pst.setString(2, item.name);
                    pst.addBatch();
                }
                pst.executeBatch();
                pst.close();
                con.close();
            } catch (SQLException ex) {
                Logger.getLogger(Bill.class.getName()).log(Level.SEVERE,
                        "CRITICAL: Failed to update stock in database!", ex);
                JOptionPane.showMessageDialog(mainFrame, "CRITICAL: Failed to update stock in database!", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}