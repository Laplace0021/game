package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());
        Box menu = Box.createVerticalBox();
        menu.add(label("THE FORGOTTEN DEPTHS", Theme.bold(16), Theme.GOLD));
        menu.add(Box.createVerticalStrut(15));
        Font title = new Font(Font.SERIF, Font.BOLD, 58);
        menu.add(label("ROGUE", title, Theme.TEXT));
        menu.add(label("DUNGEON", title, Theme.TEXT));
        menu.add(Box.createVerticalStrut(38));

        JButton start = option(menu, "BEGIN ADVENTURE", true);
        start.addActionListener(e -> {
            NameInputDialog dialog = new NameInputDialog(frame);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                frame.showRoomSelection(new Player(dialog.getPlayerName()), 1, 1, 0);
            }
        });
        option(menu, "HOW TO PLAY", false).addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Choose a route through each chamber. Defeat the boss on floor 3.\n\n" +
                "Fight enemies for loot and train to improve your stats.\n" +
                "Rest at campfires, trade at shops and equip gear in your inventory.\n\n" +
                "Use Tab to move, Space to select and Esc to close dialogs.",
                "How to Play", JOptionPane.PLAIN_MESSAGE));
        option(menu, "EXIT DUNGEON", false).addActionListener(e -> System.exit(0));
        GridBagConstraints position = new GridBagConstraints();
        position.weightx = 1;
        position.anchor = GridBagConstraints.WEST;
        position.insets = new Insets(0, 76, 0, 0);
        add(menu, position);
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JButton option(Box menu, String text, boolean primary) {
        JButton button = Theme.button(text, primary);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(300, 48));
        menu.add(button);
        menu.add(Box.createVerticalStrut(12));
        return button;
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        PixelArt.applyHints(g);
        g.drawImage(AssetManager.getImage("citadel"), 0, 0, getWidth(), getHeight(), null);
        g.dispose();
    }
}
