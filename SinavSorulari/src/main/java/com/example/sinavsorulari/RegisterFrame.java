package com.example.sinavsorulari;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
public class RegisterFrame extends JFrame {
    private JTextField     txtUsername;
    private JTextField     txtFullName;
    private JTextField     txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirm;
    private JButton        btnRegister;
    private JButton        btnBack;
    private JLabel         lblStatus;

    private LoginFrame parent;

    public RegisterFrame(LoginFrame parent) {
        this.parent = parent;
        setTitle("Register New Admin");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 40, 24, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 5, 5, 5);
        g.weightx = 1.0;
        g.gridx   = 0;

        g.gridy = 0;
        JLabel title = new JLabel("Create Admin Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(30, 60, 114));
        panel.add(title, g);

        g.gridy = 1; panel.add(new JLabel("Full Name:"), g);
        g.gridy = 2; txtFullName = new JTextField(); panel.add(txtFullName, g);

        g.gridy = 3; panel.add(new JLabel("Username:"), g);
        g.gridy = 4; txtUsername = new JTextField(); panel.add(txtUsername, g);

        g.gridy = 5; panel.add(new JLabel("Email:"), g);
        g.gridy = 6; txtEmail = new JTextField(); panel.add(txtEmail, g);

        g.gridy = 7; panel.add(new JLabel("Password:"), g);
        g.gridy = 8; txtPassword = new JPasswordField(); panel.add(txtPassword, g);

        g.gridy = 9;  panel.add(new JLabel("Confirm Password:"), g);
        g.gridy = 10; txtConfirm = new JPasswordField(); panel.add(txtConfirm, g);

        g.gridy = 11;
        lblStatus = new JLabel(" ");
        lblStatus.setForeground(Color.RED);
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        panel.add(lblStatus, g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.setBackground(Color.WHITE);
        btnRegister = btn("Register", new Color(30, 60, 114));
        btnBack     = btn("Back",     new Color(150, 50, 50));
        btnRow.add(btnRegister);
        btnRow.add(btnBack);
        g.gridy = 12;
        panel.add(btnRow, g);

        add(panel);

        btnRegister.addActionListener(e -> doRegister());
        btnBack.addActionListener(e -> { parent.setVisible(true); dispose(); });
    }

    private void doRegister() {
        try {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String email    = txtEmail.getText().trim();
            String password = new String(txtPassword.getPassword());
            String confirm  = new String(txtConfirm.getPassword());

            if (fullName.isEmpty() || username.isEmpty()
                    || email.isEmpty() || password.isEmpty()) {
                lblStatus.setText("All fields are required.");
                return;
            }
            if (password.length() < 6) {
                lblStatus.setText("Password must be at least 6 characters.");
                return;
            }
            if (!password.equals(confirm)) {
                lblStatus.setText("Passwords do not match.");
                return;
            }
            if (!email.contains("@")) {
                lblStatus.setText("Invalid email address.");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Account created for " + fullName + ".\nPlease log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            parent.setVisible(true);
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Registration error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110, 34));
        return b;
    }
}
