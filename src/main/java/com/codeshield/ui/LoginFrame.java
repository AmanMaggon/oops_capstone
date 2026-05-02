package com.codeshield.ui;

import com.codeshield.db.DBConnection;
import com.codeshield.db.UserDAO;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private UserDAO userDAO;
    private boolean isDarkMode = false;
    private JPanel mainPanel;
    private JPanel formPanel;
    private JPanel btnPanel;
    private JLabel title;
    private JLabel userLabel;
    private JLabel passLabel;
    private JButton loginBtn;
    private JButton signUpBtn;
    private JButton themeBtn;

    public LoginFrame() {
        // Ensure DB is initialized before login can happen
        DBConnection.initializeDatabase();
        userDAO = new UserDAO();

        setTitle("CodeShield - Secure Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        title = new JLabel("CodeShield Login");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(title, BorderLayout.NORTH);

        formPanel = new JPanel(new GridLayout(2, 2, 10, 20));
        userLabel = new JLabel("Username:");
        formPanel.add(userLabel);
        userField = new JTextField();
        formPanel.add(userField);

        passLabel = new JLabel("Password:");
        formPanel.add(passLabel);
        passField = new JPasswordField();
        formPanel.add(passField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> attemptLogin());
        
        signUpBtn = new JButton("Sign Up");
        signUpBtn.addActionListener(e -> openRegisterFrame());
        
        themeBtn = new JButton("\u263E Dark Mode"); // Moon icon
        themeBtn.addActionListener(e -> toggleTheme());
        
        btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.add(loginBtn);
        btnPanel.add(signUpBtn);
        btnPanel.add(themeBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        // Enter key to login
        getRootPane().setDefaultButton(loginBtn);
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

        userField.setBackground(textBg);
        userField.setForeground(textFg);
        userField.setCaretColor(textFg);

        passField.setBackground(textBg);
        passField.setForeground(textFg);
        passField.setCaretColor(textFg);

        themeBtn.setText(isDarkMode ? "\u2600 Light Mode" : "\u263E Dark Mode");
        
        // Refresh UI
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void attemptLogin() {
        String username = userField.getText();
        String password = new String(passField.getPassword());

        if (userDAO.authenticate(username, password)) {
            // Apply theme globally before opening main frame
            ThemeManager.applyTheme(isDarkMode);
            
            JOptionPane.showMessageDialog(this, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose(); // Close login window
            
            // Launch main app
            SwingUtilities.invokeLater(() -> {
                new MainFrame().setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials. Try admin/admin123", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterFrame() {
        SwingUtilities.invokeLater(() -> {
            new RegisterFrame().setVisible(true);
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
