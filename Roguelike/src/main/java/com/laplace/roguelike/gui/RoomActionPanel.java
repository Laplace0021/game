package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.entity.Boss;
import com.laplace.roguelike.entity.Mimic;
import com.laplace.roguelike.core.RewardManager;
import com.laplace.roguelike.room.BossRoom;
import com.laplace.roguelike.room.CampfireRoom;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.room.ShopRoom;
import com.laplace.roguelike.room.TrainingRoom;
import com.laplace.roguelike.room.TreasureRoom;
import com.laplace.roguelike.utils.RandomUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RoomActionPanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private Room room;
    private int floor;
    private int section;
    private int clearance;
    private boolean roomCompleted;
    private final Mimic hiddenTreasureMimic;
    private JLabel statusLabel;
    private JTextArea logArea;

    public RoomActionPanel(MainFrame mainFrame, Player player, Room room, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.room = room;
        this.floor = floor;
        this.section = section;
        this.clearance = clearance;
        hiddenTreasureMimic = room instanceof TreasureRoom && RandomUtils.chance(10)
                ? new Mimic(player.getLevel(), 20000, 2000, 150)
                : null;

        setLayout(new BorderLayout());
        setBackground(Theme.INK);

        var style = RoomSelectionPanel.styleFor(room);
        BufferedImage sprite = AssetManager.getImage(style.sprite());
        String action = room instanceof ShopRoom ? "VISIT SHOP" : room instanceof CampfireRoom ? "REST"
                : room instanceof TrainingRoom ? "TRAIN" : room instanceof TreasureRoom ? "OPEN CHEST" : "FIGHT";
        statusLabel = new JLabel();
        updateStatus();
        add(Theme.header(room.getRoomName().toUpperCase(java.util.Locale.ROOT), statusLabel), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Theme.INK);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel visualRoom = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                PixelArt.applyHints(g2);

                int w = getWidth();
                int h = getHeight();

                DungeonBackground.paint(g2, w, h);

                Theme.sprite(g2, sprite, w / 2, h / 2 + 62);
                String caption = hiddenTreasureMimic != null ? "Suspicious Treasure Chest"
                        : room instanceof TreasureRoom ? "Mystical Treasure Chest" : style.description();
                Theme.badge(g2, caption, w / 2, h / 2 + 88, style.accent());
            }
        };
        visualRoom.setPreferredSize(new Dimension(650, 320));
        visualRoom.setBorder(BorderFactory.createLineBorder(Theme.EDGE, 1));
        centerPanel.add(visualRoom, BorderLayout.CENTER);

        // Action Log
        logArea = new JTextArea("CHAMBER LOG\nYou entered " + room.getRoomName() + ".\n");
        centerPanel.add(Theme.journal(logArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Action Panel
        JPanel bottomPanel = Theme.actions();
        JButton btnInteract = Theme.button(action, true);
        JButton btnInventory = Theme.button("INVENTORY", false);
        JButton btnNext = Theme.button("CONTINUE", true);
        JButton btnMenu = Theme.button("MAIN MENU", false);
        btnNext.setEnabled(false);

        btnInteract.addActionListener(e -> {
            if (roomCompleted || !player.isAlive()) return;
            if (room instanceof BossRoom bossRoom) {
                mainFrame.showBattle(player, bossRoom.createBoss(player), room, floor, section, clearance);
            } else if (room instanceof EnemyRoom enemyRoom) {
                Enemy enemy = enemyRoom.createEnemy(player, clearance, floor);
                mainFrame.showBattle(player, enemy, room, floor, section, clearance);
            } else if (room instanceof TreasureRoom) {
                if (hiddenTreasureMimic != null) {
                    logArea.append("The treasure chest springs to life!\n");
                    mainFrame.showBattle(player, hiddenTreasureMimic, room, floor, section, clearance);
                } else {
                    RewardManager.giveTreasureRoomReward(player, floor, false);
                    logArea.append("You opened the chest safely and claimed its reward.\n");
                    completeRoom(btnInteract, btnNext);
                }
            } else if (room instanceof ShopRoom) {
                ShopDialog shop = new ShopDialog(mainFrame, player);
                shop.setVisible(true);
                updateStatus();
                completeRoom(btnInteract, btnNext);
            } else if (room instanceof CampfireRoom) {
                player.heal(player.getMaxHp());
                logArea.append("You rested by the campfire and recovered all HP.\n");
                completeRoom(btnInteract, btnNext);
            } else if (room instanceof TrainingRoom) {
                String[] choices = {"Attack", "Defense", "Max HP"};
                int choice = JOptionPane.showOptionDialog(this, "Choose a training focus.", "Training Room",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
                if (choice >= 0) {
                    double multiplier = RandomUtils.randomDouble(0.05, 0.1);
                    int gain;
                    if (choice == 0) {
                        gain = Math.max(1, (int) (player.getAtk() * multiplier));
                        player.addAtk(gain);
                    } else if (choice == 1) {
                        gain = Math.max(1, (int) (player.getDef() * multiplier));
                        player.addDef(gain);
                    } else {
                        gain = Math.max(1, (int) (player.getMaxHp() * multiplier));
                        player.addMaxHp(gain);
                    }
                    int exp = RandomUtils.randomInt(100, 200);
                    player.addExp(exp);
                    logArea.append("Training improved your " + choices[choice] + " by " + gain + " and granted " + exp + " EXP.\n");
                    completeRoom(btnInteract, btnNext);
                }
            } else {
                try {
                    room.enter(player, clearance, floor);
                    logArea.append("Interaction completed in " + room.getRoomName() + ".\n");
                    updateStatus();
                    completeRoom(btnInteract, btnNext);
                } catch (Exception ex) {
                    logArea.append("Could not complete this room: " + ex.getMessage() + "\n");
                }
            }
            if (!player.isAlive()) {
                JOptionPane.showMessageDialog(this, player.getName() + " died in the dungeon...", "Game Over", JOptionPane.ERROR_MESSAGE);
                mainFrame.showMenuPanel();
            }
        });

        btnInventory.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
        });

        btnNext.addActionListener(e -> {
            if (!roomCompleted || !player.isAlive()) return;
            int maxSection = switch (floor) {
                case 1 -> 6;
                case 2 -> 7;
                case 3 -> 8;
                default -> 6;
            };

            int nextSection = section + 1;
            int nextFloor = floor;
            if (nextSection > maxSection) {
                nextSection = 1;
                nextFloor++;
                if (nextFloor > 3) {
                    JOptionPane.showMessageDialog(this, "CONGRATULATIONS! You conquered the Dungeon!", "Victory", JOptionPane.INFORMATION_MESSAGE);
                    mainFrame.showMenuPanel();
                    return;
                }
            }

            mainFrame.showRoomSelection(player, nextFloor, nextSection, clearance + 1);
        });

        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());

        bottomPanel.add(btnInteract);
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnNext);
        bottomPanel.add(btnMenu);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateStatus() {
        statusLabel.setText(String.format("%s    HP %d/%d    GOLD %d    FLOOR %d · ROOM %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), floor, section));
    }

    private void completeRoom(JButton interactionButton, JButton nextButton) {
        roomCompleted = true;
        interactionButton.setEnabled(false);
        nextButton.setEnabled(true);
        nextButton.requestFocusInWindow();
        updateStatus();
    }
}
