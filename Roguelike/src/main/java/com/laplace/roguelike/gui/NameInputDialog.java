package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;

public class NameInputDialog extends JDialog {
    private JTextField nameField;
    private String playerName = null;
    private boolean confirmed = false;

    public NameInputDialog(Frame parent) {
        super(parent, "Enter Hero Name", true);
        setSize(400, 220);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(20, 20, 30));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel label = new JLabel("Enter Your Hero's Name:");
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(new Color(230, 215, 120));
        panel.add(label, gbc);

        nameField = new JTextField(15);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        nameField.setBackground(new Color(35, 35, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        panel.add(nameField, gbc);

        JButton startButton = new JButton("BEGIN ADVENTURE");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(new Color(60, 120, 60));
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        startButton.addActionListener(e -> {
            String text = nameField.getText().trim();
            if (!text.isEmpty()) {
                playerName = text;
                confirmed = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Name cannot be empty!", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        panel.add(startButton, gbc);

        add(panel, BorderLayout.CENTER);
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
