package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class MenuPanel extends JPanel {
    private final Box menu = Box.createVerticalBox();
    private final JTextField field = new JTextField();
    private final JLabel hint = label("Enter a hero name to get started.", Theme.bold(13), Theme.TEXT);
    private final JButton start = Theme.button("BEGIN ADVENTURE", true);
    private final JButton rename = Theme.button("CHANGE NAME", false);
    private String heroName = Preferences.userNodeForPackage(MenuPanel.class).get("heroName", "");

    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());
        GridBagConstraints position = new GridBagConstraints();
        position.weightx = 1;
        position.anchor = GridBagConstraints.WEST;
        position.insets = new Insets(0, 76, 0, 0);
        add(menu, position);
        field.setFont(Theme.bold(18));
        field.setBackground(Theme.PANEL);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.GOLD);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        field.getAccessibleContext().setAccessibleName("Hero name");
        field.addActionListener(e -> saveName());
        start.addActionListener(e -> frame.showRoomSelection(new Player(heroName), 1, 1, 0));
        rename.addActionListener(e -> showMenu(true));
        showMenu(heroName.isBlank());
    }

    private void saveName() {
        String name = field.getText().strip();
        if (name.isEmpty() || name.length() > 20) {
            hint.setText("Use 1–20 characters.");
            field.requestFocusInWindow();
            return;
        }
        heroName = name;
        Preferences.userNodeForPackage(MenuPanel.class).put("heroName", name);
        showMenu(false);
    }

    private void showMenu(boolean editing) {
        menu.removeAll();
        menu.add(label("THE FORGOTTEN DEPTHS", Theme.bold(16), Theme.GOLD));
        menu.add(Box.createVerticalStrut(15));
        Font title = new Font(Font.SERIF, Font.BOLD, 58);
        menu.add(label("ROGUE", title, Theme.TEXT));
        menu.add(label("DUNGEON", title, Theme.TEXT));
        menu.add(Box.createVerticalStrut(24));
        if (editing) {
            hint.setText("Enter a hero name to get started.");
            menu.add(hint);
            menu.add(Box.createVerticalStrut(10));
            field.setText(heroName);
            field.selectAll();
            row(field);
            JButton save = Theme.button("SAVE NAME", true);
            save.addActionListener(e -> saveName());
            row(save);
        } else {
            menu.add(label("HERO   /   " + heroName, Theme.bold(16), Theme.GOLD));
            menu.add(Box.createVerticalStrut(14));
            row(start);
            row(rename);
            JButton help = Theme.button("HOW TO PLAY", false);
            help.addActionListener(e -> GameOverlay.message(this, "How to Play", DialogStyles.label(
                    "<html>Choose a route and defeat the boss on floor 3.<br><br>" +
                    "Fight for loot, train, rest and trade.<br>Equip gear in Character.<br><br>" +
                    "Tab / Space: navigate and select<br>1–3: choose a route<br>" +
                    "Esc: close a panel<br>F11: toggle fullscreen</html>", 16, Theme.TEXT),
                    help::requestFocusInWindow));
            row(help);
        }
        JButton exit = Theme.button("EXIT DUNGEON", false);
        exit.addActionListener(e -> System.exit(0));
        row(exit);
        menu.add(label("F11   /   TOGGLE FULLSCREEN", Theme.bold(13), DialogStyles.MUTED));
        revalidate();
        repaint();
        SwingUtilities.invokeLater(this::focusStart);
    }

    private void focusStart() {
        (field.isShowing() ? field : start).requestFocusInWindow();
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private void row(JComponent component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        component.setPreferredSize(new Dimension(300, 46));
        component.setMaximumSize(new Dimension(300, 46));
        menu.add(component);
        menu.add(Box.createVerticalStrut(12));
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        PixelArt.applyHints(g);
        g.drawImage(AssetManager.getImage("citadel"), 0, 0, getWidth(), getHeight(), null);
        g.dispose();
    }
}
