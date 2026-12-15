package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    public MenuPanel(MainFrame mainFrame) {
        setLayout(new GridBagLayout());
        setBackground(new Color(15, 15, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.anchor = GridBagConstraints.CENTER;

        // Title Label
        JLabel titleLabel = new JLabel("ROGUE DUNGEON");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 48));
        titleLabel.setForeground(new Color(240, 215, 100));
        add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Defeat monsters, collect legendary loot, conquer the abyss.");
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 15));
        subtitleLabel.setForeground(new Color(150, 150, 175));
        add(subtitleLabel, gbc);

        // Spacer
        gbc.insets = new Insets(30, 0, 15, 0);

        // Begin Adventure Button
        JButton startButton = createStyledButton("BEGIN ADVENTURE");
        startButton.addActionListener(e -> {
            NameInputDialog dialog = new NameInputDialog(mainFrame);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                String playerName = dialog.getPlayerName();
                com.laplace.roguelike.entity.Player player = new com.laplace.roguelike.entity.Player(playerName);
                mainFrame.showRoomSelection(player, 1, 1, 0);
            }
        });
        add(startButton, gbc);

        // How to Play Button
        gbc.insets = new Insets(10, 0, 10, 0);
        JButton howToPlayButton = createStyledButton("HOW TO PLAY");
        howToPlayButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "How to Play:\n" +
                            "- Enter your hero name and begin adventure.\n" +
                            "- Choose your procedurally generated rooms (Enemy, Treasure, Campfire, Shop, etc.).\n" +
                            "- Manage your inventory, gear, and defeat the Boss on Floor 3!",
                    "How to Play", JOptionPane.INFORMATION_MESSAGE);
        });
        add(howToPlayButton, gbc);

        // Exit Button
        JButton exitButton = createStyledButton("EXIT");
        exitButton.setBackground(new Color(95, 45, 45));
        exitButton.addActionListener(e -> System.exit(0));
        add(exitButton, gbc);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 55, 80));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 140), 2),
                BorderFactory.createEmptyBorder(12, 30, 12, 30)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(80, 80, 120));
                button.setForeground(new Color(255, 230, 120));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(55, 55, 80));
                button.setForeground(Color.WHITE);
            }
        });

        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int w = getWidth();
        int h = getHeight();
        GradientPaint gp = new GradientPaint(0, 0, new Color(12, 12, 20), 0, h, new Color(30, 20, 35));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);
    }
}
