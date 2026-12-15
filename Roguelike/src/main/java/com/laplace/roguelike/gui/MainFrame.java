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
    private final GraphicsDevice display = getGraphicsConfiguration().getDevice();

    public MainFrame() {
        super("Rogue Dungeon");
        setUndecorated(true);
        setResizable(false);
        UIManager.put("Panel.background", Theme.INK);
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

        getRootPane().registerKeyboardAction(e -> toggleFullscreen(),
                KeyStroke.getKeyStroke("F11"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        toggleFullscreen();
    }

    private void toggleFullscreen() {
        if (display.getFullScreenWindow() == this) {
            display.setFullScreenWindow(null);
            Rectangle bounds = getGraphicsConfiguration().getBounds();
            setSize(Math.min(950, bounds.width), Math.min(650, bounds.height));
            setLocationRelativeTo(null);
        } else {
            display.setFullScreenWindow(this);
        }
    }

    void finishRun(boolean victory) {
        GameOverlay.message(containerPanel, victory ? "Victory" : "Game Over",
                DialogStyles.label(victory ? "Dungeon Cleared!" : "You were slain...", 18, Theme.TEXT),
                this::showMenuPanel);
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
            if (getGlassPane().isVisible()) return;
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
