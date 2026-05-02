package com.church;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {

    private JTextField usernameField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();
    private Consumer<Boolean> callback;

    public LoginFrame(Consumer<Boolean> callback) {
        this.callback = callback;

        setTitle("Church System Login");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        setContentPane(buildUI());
    }

    private JPanel buildUI() {

        JPanel background = new JPanel();
        background.setBackground(new Color(245, 247, 250));
        background.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(320, 200));
        card.setBackground(Color.WHITE);
        card.setLayout(null);

        // Title
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setBounds(90, 10, 200, 30);
        card.add(title);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userLabel.setBounds(30, 50, 100, 20);
        card.add(userLabel);

        usernameField.setBounds(30, 70, 260, 30);
        card.add(usernameField);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        passLabel.setBounds(30, 105, 100, 20);
        card.add(passLabel);

        passwordField.setBounds(30, 125, 260, 30);
        card.add(passwordField);

        // Button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(30, 165, 260, 32);
        loginBtn.setBackground(new Color(0, 123, 255));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 13));

        card.add(loginBtn);

        loginBtn.addActionListener(e -> doLogin());

        background.add(card);
        return background;
    }

    private void doLogin() {

        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        AuthService authService = new AuthService();

        boolean ok = authService.login(user, pass);

        if (ok) {
            dispose();
            callback.accept(true);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }}