package menufood04;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.awt.Color;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Fram02 {
   private JFrame mainFrame;
   private JLabel headerLabel;
   private JPanel controlPanel;

   public Fram02() {
      prepareGUI();
      showButtonDemo();
   }

   public static void main(String[] args) {
      SwingUtilities.invokeLater(() -> {
         new Frame01();
      });
   }

   private void prepareGUI() {
      mainFrame = new JFrame("Canteen Management System ");
      mainFrame.setBounds(100, 100, 700, 400);
      mainFrame.setLayout(new GridLayout(3, 1));

      mainFrame.getContentPane().setBackground(new Color(40, 50, 60));

      mainFrame.addWindowListener(new WindowAdapter() {
         @Override
         public void windowClosing(WindowEvent windowEvent) {
            System.exit(0);
         }
      });

      headerLabel = new JLabel("CMS", JLabel.CENTER);
      headerLabel.setFont(new Font("Arial", Font.BOLD, 27));
      headerLabel.setForeground(Color.white);

      controlPanel = new JPanel();
      controlPanel.setLayout(new GridLayout(1, 5, 10, 0));
      controlPanel.setBackground(new Color(40, 50, 60));

      mainFrame.add(headerLabel);
      mainFrame.add(controlPanel);

      JLabel emptyLabel = new JLabel();
      mainFrame.add(emptyLabel);

      mainFrame.setLocationRelativeTo(null);
      mainFrame.setVisible(true);
   }

   public void showButtonDemo() {
      JButton foodInfoButton = new JButton("Food Info");
      JButton billingInfoButton = new JButton("Billing Info");
      JButton insertItemButton = new JButton("Add Item");
      JButton updateItemButton = new JButton("Update Item");
      JButton deleteItemButton = new JButton("Delete Item");

      foodInfoButton.addActionListener(e -> new Iteminfo());
      billingInfoButton.addActionListener(e -> new Bill());
      insertItemButton.addActionListener(e -> new Addfood());
      updateItemButton.addActionListener(e -> new Update());
      deleteItemButton.addActionListener(e -> new Deletfood());

      controlPanel.add(foodInfoButton);
      controlPanel.add(billingInfoButton);
      controlPanel.add(insertItemButton);
      controlPanel.add(updateItemButton);
      controlPanel.add(deleteItemButton);
   }
}