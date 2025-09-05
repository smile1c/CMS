package menufood04;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Frame01 {

    private JFrame mainFrame;
    private JTextField userField;
    private JPasswordField passField; // ใช้ JPasswordField เพื่อความปลอดภัย

    Frame01() {
        prepareGUI();
    }

    private void prepareGUI() {
        mainFrame = new JFrame("Login - Restaurant Management");
        mainFrame.setSize(400, 250);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // ปิดโปรแกรมเมื่อปิดหน้านี้
        mainFrame.setLayout(new GridBagLayout()); // ใช้ Layout ที่จัดกลางได้ดี

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // ระยะห่างระหว่าง components

        // --- Title ---
        JLabel titleLabel = new JLabel("LOGIN");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // ทำให้ title อยู่ตรงกลาง
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1; // รีเซ็ต gridwidth
        gbc.anchor = GridBagConstraints.WEST; // จัดชิดซ้าย

        // --- Username ---
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        userField = new JTextField(15); // กำหนดขนาดช่องข้อความ
        panel.add(userField, gbc);

        // --- Password ---
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        passField = new JPasswordField(15);
        panel.add(passField, gbc);

        // --- Login Button ---
        JButton loginButton = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginButton, gbc);

        // --- Action Listener for Login Button ---
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        // ทำให้กด Enter ในช่อง password แล้ว login ได้
        passField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        mainFrame.add(panel);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void login() {
        // 1. ตั้งค่า username และ password ที่ถูกต้องที่นี่
        String correctUser = "admin";
        String correctPass = "123";

        String user = userField.getText();
        String pass = new String(passField.getPassword());

        // 2. ตรวจสอบ username และ password
        if (user.equals(correctUser) && pass.equals(correctPass)) {
            JOptionPane.showMessageDialog(mainFrame, "Login Successful!");
            new Fram02();
            mainFrame.dispose();
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Invalid Username or Password", "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
