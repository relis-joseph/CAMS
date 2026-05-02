package com.church;

import javax.swing.*;
import java.awt.*;

public class SplashScreenFrame extends JWindow {

    private final JLabel statusLabel = new JLabel("Starting...", SwingConstants.CENTER);

    public SplashScreenFrame() {
        setSize(400, 250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Church App", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(title, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(panel);
    }

    public void setStatus(String text) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(text));
    }
}