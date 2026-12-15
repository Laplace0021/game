package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private static final Color GOLD = new Color(244, 211, 125);

    public MenuPanel(MainFrame mainFrame) {
        setLayout(new GridBagLayout());
        setOpaque(true);

        JPanel menuCard = new JPanel();
        menuCard.setOpaque(false);
        menuCard.setLayout(new BoxLayout(menuCard, BoxLayout.Y_AXIS));
        menuCard.setBorder(BorderFactory.createEmptyBorder(34, 48, 34, 48));
        menuCard.setPreferredSize(new Dimension(560, 470));

        JLabel eyebrow = centeredLabel("✦  THE FORGOTTEN DEPTHS  ✦", new Font(Font.MONOSPACED, Font.BOLD, 13),
                new Color(196, 164, 103));
        JLabel title = centeredLabel("ROGUE DUNGEON", new Font(Font.MONOSPACED, Font.BOLD, 38), GOLD);
        JLabel subtitle = centeredLabel("DESCEND. SURVIVE. BECOME LEGEND.",
                new Font(Font.MONOSPACED, Font.PLAIN, 12), new Color(201, 194, 177));
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        menuCard.add(eyebrow);
        menuCard.add(Box.createVerticalStrut(13));
        menuCard.add(title);
        menuCard.add(Box.createVerticalStrut(10));
        menuCard.add(subtitle);
        menuCard.add(Box.createVerticalStrut(22));

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(132, 102, 65));
        separator.setMaximumSize(new Dimension(390, 1));
        separator.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuCard.add(separator);
        menuCard.add(Box.createVerticalStrut(24));

        JButton startButton = createStyledButton("BEGIN ADVENTURE", true);
        startButton.addActionListener(e -> {
            NameInputDialog dialog = new NameInputDialog(mainFrame);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                Player player = new Player(dialog.getPlayerName());
                mainFrame.showRoomSelection(player, 1, 1, 0);
            }
        });
        menuCard.add(startButton);
        menuCard.add(Box.createVerticalStrut(12));

        JButton howToPlayButton = createStyledButton("HOW TO PLAY", false);
        howToPlayButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "How to Play:\n" +
                        "- Enter your hero name and begin adventure.\n" +
                        "- Choose your procedurally generated rooms (Enemy, Treasure, Campfire, Shop, etc.).\n" +
                        "- Manage your inventory, gear, and defeat the Boss on Floor 3!",
                "How to Play", JOptionPane.INFORMATION_MESSAGE));
        menuCard.add(howToPlayButton);
        menuCard.add(Box.createVerticalStrut(12));

        JButton exitButton = createStyledButton("EXIT DUNGEON", false);
        exitButton.setForeground(new Color(220, 155, 143));
        exitButton.addActionListener(e -> System.exit(0));
        menuCard.add(exitButton);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        add(menuCard, constraints);
    }

    private JLabel centeredLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JButton createStyledButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.MONOSPACED, Font.BOLD, primary ? 15 : 13));
        button.setForeground(primary ? new Color(255, 239, 192) : new Color(223, 220, 210));
        button.setBackground(primary ? new Color(113, 76, 43) : new Color(49, 48, 57));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(390, 48));
        button.setPreferredSize(new Dimension(390, 48));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? new Color(221, 181, 103) : new Color(116, 105, 89), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Color normal = button.getBackground();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                button.setBackground(primary ? new Color(147, 101, 53) : new Color(70, 65, 65));
                button.setForeground(GOLD);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                button.setBackground(normal);
                button.setForeground(primary ? new Color(255, 239, 192) : new Color(223, 220, 210));
            }
        });
        return button;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        int width = getWidth();
        int height = getHeight();
        DungeonBackground.paint(g, width, height);

        g.setComposite(AlphaComposite.SrcOver.derive(0.62f));
        g.setColor(new Color(8, 8, 16));
        g.fillRect(0, 0, width, height);
        g.setComposite(AlphaComposite.SrcOver);

        int pillarWidth = Math.max(38, width / 16);
        for (int x : new int[]{0, width - pillarWidth}) {
            g.setColor(new Color(15, 14, 23, 205));
            g.fillRect(x, 0, pillarWidth, height);
            g.setColor(new Color(82, 77, 82, 165));
            g.fillRect(x + pillarWidth / 3, 0, 3, height);
            g.setColor(new Color(112, 87, 60, 180));
            g.fillRect(x, height - 80, pillarWidth, 4);
        }

        g.setColor(new Color(6, 6, 12, 130));
        g.fillRect(0, height - 76, width, 76);
        g.setColor(new Color(106, 91, 72, 190));
        g.fillRect(0, height - 78, width, 3);
        paintTorch(g, Math.max(42, width / 11), Math.max(88, height / 5));
        paintTorch(g, width - Math.max(42, width / 11), Math.max(88, height / 5));
        g.dispose();
    }

    private void paintTorch(Graphics2D g, int centerX, int topY) {
        g.setColor(new Color(73, 49, 37));
        g.fillRect(centerX - 3, topY + 18, 6, 28);
        g.setColor(new Color(207, 108, 45));
        g.fillRect(centerX - 6, topY + 5, 12, 18);
        g.setColor(new Color(245, 194, 86));
        g.fillRect(centerX - 3, topY, 6, 15);
        g.setColor(new Color(255, 233, 154));
        g.fillRect(centerX - 1, topY + 2, 3, 8);
        g.setColor(new Color(129, 83, 48));
        g.fillRect(centerX - 9, topY + 42, 18, 4);
    }
}
