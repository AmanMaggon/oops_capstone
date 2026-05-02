package com.codeshield.ui;

import com.codeshield.db.UserDAO;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JPasswordField confirmPassField;
    private UserDAO userDAO;
    private boolean isDarkMode = false;
    private JPanel mainPanel;
    private JPanel formPanel;
    private JPanel btnPanel;
    private JLabel title;
    private JLabel userLabel;
    private JLabel passLabel;
    private JLabel confirmPassLabel;
    private JButton registerBtn;
    private JButton themeBtn;

    public RegisterFrame() {
        userDAO = new UserDAO();

        setTitle("CodeShield - Sign Up");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(title, BorderLayout.NORTH);

        formPanel = new JPanel(new GridLayout(3, 2, 10, 20));
        userLabel = new JLabel("Username:");
        formPanel.add(userLabel);
        userField = new JTextField();
        formPanel.add(userField);

        passLabel = new JLabel("Password:");
        formPanel.add(passLabel);
        passField = new JPasswordField();
        formPanel.add(passField);

        confirmPassLabel = new JLabel("Confirm Password:");
        formPanel.add(confirmPassLabel);
        confirmPassField = new JPasswordField();
        formPanel.add(confirmPassField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        registerBtn = new JButton("Register");
        registerBtn.addActionListener(e -> attemptRegister());
        
        themeBtn = new JButton("\u263E Dark Mode");
        themeBtn.addActionListener(e -> toggleTheme());
        
        btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.add(registerBtn);
        btnPanel.add(themeBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        getRootPane().setDefaultButton(registerBtn);
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        Color bg = isDarkMode ? new Color(43, 43, 43) : UIManager.getColor("Panel.background");
        Color fg = isDarkMode ? Color.WHITE : UIManager.getColor("Label.foreground");
        Color textBg = isDarkMode ? new Color(60, 63, 65) : Color.WHITE;
        Color textFg = isDarkMode ? Color.WHITE : Color.BLACK;

        mainPanel.setBackground(bg);
        formPanel.setBackground(bg);
        btnPanel.setBackground(bg);

        title.setForeground(fg);
        userLabel.setForeground(fg);
        passLabel.setForeground(fg);
        confirmPassLabel.setForeground(fg);

        userField.setBackground(textBg);
        userField.setForeground(textFg);
        userField.setCaretColor(textFg);

        passField.setBackground(textBg);
        passField.setForeground(textFg);
        passField.setCaretColor(textFg);
        
        confirmPassField.setBackground(textBg);
        confirmPassField.setForeground(textFg);
        confirmPassField.setCaretColor(textFg);

        themeBtn.setText(isDarkMode ? "\u2600 Light Mode" : "\u263E Dark Mode");
        
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void attemptRegister() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        String confirmPassword = new String(confirmPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userDAO.registerUser(username, password)) {
            JOptionPane.showMessageDialog(this, "Account created successfully! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose(); // Close register window
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different one.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
