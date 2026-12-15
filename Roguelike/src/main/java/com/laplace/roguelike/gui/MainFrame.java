package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.room.Room;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    CardLayout cardLayout = new CardLayout();
    JPanel containerPanel = new JPanel(cardLayout);
    MenuPanel menuPanel;

    public MainFrame() {
        super("Rogue Dungeon - Do Swarm & Gemini");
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
        RoomSelectionPanel roomPanel = new RoomSelectionPanel(this, player, floor, section, clearance);
        containerPanel.add(roomPanel, "ROOM_SEL_" + floor + "_" + section + "_" + clearance);
        cardLayout.show(containerPanel, "ROOM_SEL_" + floor + "_" + section + "_" + clearance);
    }

    public void showRoomAction(Player player, Room room, int floor, int section, int clearance) {
        RoomActionPanel actionPanel = new RoomActionPanel(this, player, room, floor, section, clearance);
        containerPanel.add(actionPanel, "ROOM_ACT_" + floor + "_" + section + "_" + clearance);
        cardLayout.show(containerPanel, "ROOM_ACT_" + floor + "_" + section + "_" + clearance);
    }

    public void showBattle(Player player, Enemy enemy, int floor, int section, int clearance, boolean isBoss) {
        BattlePanel battlePanel = new BattlePanel(this, player, enemy, floor, section, clearance, isBoss);
        containerPanel.add(battlePanel, "BATTLE_" + floor + "_" + section + "_" + System.currentTimeMillis());
        cardLayout.show(containerPanel, "BATTLE_" + floor + "_" + section + "_" + System.currentTimeMillis());
    }

    public void showMenuPanel() {
        cardLayout.show(containerPanel, "MENU");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}
