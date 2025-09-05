package menufood04;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Iteminfo {
    private JFrame mainFrame;
    private JTable table;
    private DefaultTableModel tableModel;

    Iteminfo() {
        prepareGUI();
        loadData();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Food Item Information");
        mainFrame.setSize(600, 400);
        mainFrame.setLayout(new BorderLayout());
        mainFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columnNames = { "ID", "Name", "Price", "Quantity" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadData());
        bottomPanel.add(refreshButton);

        mainFrame.add(scrollPane, BorderLayout.CENTER);
        mainFrame.add(bottomPanel, BorderLayout.SOUTH);

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void loadData() {
        tableModel.setRowCount(0);

        DBConnection db = new DBConnection();
        Connection con = db.mkDataBase();

        if (con != null) {
            try {
                String sql = "SELECT f_id, f_name, f_prize, f_quantity FROM restaurantei.food ORDER BY f_name ASC";
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql);

                while (rs.next()) {
                    int id = rs.getInt("f_id");
                    String name = rs.getString("f_name");
                    double price = rs.getDouble("f_prize");
                    int quantity = rs.getInt("f_quantity");

                    tableModel.addRow(new Object[] { id, name, price, quantity });
                }
                rs.close();
                stmt.close();
                con.close();
            } catch (SQLException ex) {
                Logger.getLogger(Iteminfo.class.getName()).log(Level.SEVERE, "SQL Error while loading data.", ex);
                JOptionPane.showMessageDialog(mainFrame, "Failed to load data from the database.", "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}