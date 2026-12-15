package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.room.ShopRoom;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    CardLayout cardLayout = new CardLayout();
    JPanel containerPanel = new JPanel(cardLayout);
    MenuPanel menuPanel;
    private JPanel current;

    public MainFrame() {
        super("Rogue Dungeon");
        setMinimumSize(new Dimension(900, 620));
        UIManager.put("OptionPane.background", Theme.INK);
        UIManager.put("Panel.background", Theme.INK);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT);
        UIManager.put("OptionPane.messageFont", new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        UIManager.put("Button.background", Theme.GOLD);
        UIManager.put("Button.foreground", Theme.INK);
        UIManager.put("Button.disabledText", new Color(0x9199ae));
        setSize(950, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        menuPanel = new MenuPanel(this);
        containerPanel.add(menuPanel, "MENU");

        add(containerPanel);
        cardLayout.show(containerPanel, "MENU");

        setVisible(true);
    }

    public void showRoomSelection(Player player, int floor, int section, int clearance) {
        showScreen(new RoomSelectionPanel(this, player, floor, section, clearance));
    }

    public void showRoomAction(Player player, Room room, int floor, int section, int clearance) {
        if (room instanceof EnemyRoom monster) {
            Enemy enemy = monster.createEnemy(player, clearance, floor);
            showBattle(player, enemy, room, floor, section, clearance);
            return;
        }
        RoomActionPanel panel = new RoomActionPanel(this, player, room, floor, section, clearance);
        showScreen(panel);
        if (room instanceof ShopRoom) panel.visitShop();
    }

    public void showBattle(Player player, Enemy enemy, Room room, int floor, int section, int clearance) {
        showScreen(new BattlePanel(this, player, enemy, room, floor, section, clearance));
    }

    public void showMenuPanel() {
        showScreen(menuPanel);
    }

    private void showScreen(JPanel screen) {
        if (current != null) containerPanel.remove(current);
        current = screen == menuPanel ? null : screen;
        if (current != null) containerPanel.add(current, "PLAY");
        cardLayout.show(containerPanel, current == null ? "MENU" : "PLAY");
        SwingUtilities.invokeLater(() -> {
            if (!isFocused()) requestFocus();
            Component first = getFocusTraversalPolicy().getFirstComponent(this);
            if (first != null) first.requestFocusInWindow();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}
