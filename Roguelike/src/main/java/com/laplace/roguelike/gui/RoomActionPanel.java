package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Enemy;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class RoomActionPanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private String resultMessage;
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
        this.floor = floor;
        this.section = section;
        this.clearance = clearance;
        hiddenTreasureMimic = room instanceof TreasureRoom && RandomUtils.chance(10)
                ? TreasureRoom.createMimic(player)
                : null;

        setLayout(new BorderLayout());
        setBackground(Theme.INK);

        var style = RoomSelectionPanel.styleFor(room);
        BufferedImage sprite = AssetManager.getImage(switch (room) {
            case CampfireRoom camp -> "scene-object-campfire";
            case TrainingRoom training -> "scene-object-training";
            case ShopRoom shop -> "scene-object-shop";
            case BossRoom boss -> "scene-object-boss";
            case TreasureRoom treasure -> "scene-object-chest";
            default -> style.sprite();
        });
        String action = room instanceof TreasureRoom ? "OPEN CHEST" : "FIGHT";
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

                DungeonBackground.paint(g2, w, h, room);
                double scale = Math.min(w / 450.0, h / 190.0);
                int sw = (int) Math.round(sprite.getWidth() * scale);
                int sh = (int) Math.round(sprite.getHeight() * scale);
                int base = h * 72 / 100;
                g2.setColor(new Color(0, 0, 0, 115));
                g2.fillOval((w - sw) / 2, base - 9, sw, 18);
                g2.drawImage(sprite, (w - sw) / 2, base - sh, sw, sh, null);
                String caption = room instanceof TreasureRoom ? "Mystical Treasure Chest" : style.description();
                if (resultMessage != null) {
                    Theme.badge(g2, resultMessage, w / 2, base + 6, Theme.GOLD);
                    String hint = room instanceof CampfireRoom ? "Click anywhere" : "Click the background";
                    Theme.badge(g2, hint + " or press Enter to continue", w / 2, base + 46, Theme.TEXT);
                } else {
                    Theme.badge(g2, caption, w / 2, (base + h - 34) / 2, style.accent());
                }
            }
        };
        visualRoom.setPreferredSize(new Dimension(650, 320));
        visualRoom.setBorder(BorderFactory.createLineBorder(Theme.EDGE, 1));
        centerPanel.add(visualRoom, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        if (room instanceof CampfireRoom) {
            int recovered = player.getMaxHp() - player.getHp();
            player.heal(recovered);
            resultMessage = recovered == 0 ? "Rest complete  ·  HP already full"
                    : "Rest complete  ·  Recovered +" + recovered + " HP";
            roomCompleted = true;
            updateStatus();
            enableAdvance(this);
            return;
        }

        // Action Log
        logArea = new JTextArea("CHAMBER LOG\nYou entered " + room.getRoomName() + ".\n");
        JPanel training = room instanceof TrainingRoom ? new JPanel(new BorderLayout(0, 12)) : null;
        if (training != null) {
            centerPanel.add(training, BorderLayout.SOUTH);
            installTraining(visualRoom, training);
        }

        // Bottom Action Panel
        JPanel bottomPanel = Theme.actions();
        JButton btnInteract = Theme.button(action, true);
        JButton btnCharacter = Theme.button("CHARACTER", false);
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
                    RewardPanel.showIn(centerPanel, "TREASURE FOUND",
                            RewardManager.giveTreasureRoomReward(player, floor, false));
                    logArea.append("You opened the chest safely and claimed its reward.\n");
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

        btnCharacter.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
            if (training != null && !roomCompleted) {
                training.removeAll();
                installTraining(visualRoom, training);
                training.revalidate();
                training.repaint();
            }
        });

        btnNext.addActionListener(e -> advance());

        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());

        boolean direct = room instanceof TrainingRoom || room instanceof ShopRoom;
        if (!direct) bottomPanel.add(btnInteract);
        bottomPanel.add(btnCharacter);
        bottomPanel.add(Theme.logButton(logArea));
        if (!direct) bottomPanel.add(btnNext);
        bottomPanel.add(btnMenu);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    void visitShop() {
        new ShopDialog(mainFrame, player).setVisible(true);
        roomCompleted = true;
        advance();
    }

    private void advance() {
        if (!roomCompleted || !player.isAlive() || !isShowing()) return;
        roomCompleted = false;
        int lastSection = floor + 5;
        if (section < lastSection) {
            mainFrame.showRoomSelection(player, floor, section + 1, clearance + 1);
        } else if (floor < 3) {
            mainFrame.showRoomSelection(player, floor + 1, 1, clearance + 1);
        } else {
            JOptionPane.showMessageDialog(this, "Dungeon Cleared!", "Victory", JOptionPane.INFORMATION_MESSAGE);
            mainFrame.showMenuPanel();
        }
    }

    private void installTraining(JPanel scene, JPanel options) {
        options.setBackground(Theme.INK);
        JLabel prompt = DialogStyles.label("Choose a focus   ·   +5–10% and 100–200 EXP", 16, Theme.TEXT);
        prompt.setHorizontalAlignment(SwingConstants.CENTER);
        options.add(prompt, BorderLayout.NORTH);
        JPanel choices = new JPanel(new GridLayout(1, 3, 12, 0));
        choices.setOpaque(false);
        String[] names = {"Attack", "Defense", "Max HP"};
        String[] units = {"ATK", "DEF", "MAX HP"};
        int[] stats = {player.getAtk(), player.getDef(), player.getMaxHp()};
        for (int i = 0; i < names.length; i++) {
            int index = i;
            JButton train = Theme.button(names[i] + "  ·  " + stats[i], true);
            train.addActionListener(e -> {
                if (roomCompleted) return;
                int gain = Math.max(1, (int) (stats[index] * RandomUtils.randomDouble(0.05, 0.1)));
                switch (index) {
                    case 0 -> player.addAtk(gain);
                    case 1 -> player.addDef(gain);
                    case 2 -> player.addMaxHp(gain);
                }
                int exp = RandomUtils.randomInt(100, 200);
                player.addExp(exp);
                resultMessage = "+" + gain + " " + units[index] + "   ·   +" + exp + " EXP";
                logArea.append(resultMessage + "\n");
                roomCompleted = true;
                updateStatus();
                options.setVisible(false);
                scene.repaint();
                enableAdvance(scene);
            });
            choices.add(train);
        }
        options.add(choices, BorderLayout.CENTER);
    }

    private void enableAdvance(JPanel scene) {
        scene.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        scene.setFocusable(true);
        scene.requestFocusInWindow();
        scene.registerKeyboardAction(event -> advance(), KeyStroke.getKeyStroke("ENTER"), WHEN_IN_FOCUSED_WINDOW);
        scene.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) advance();
            }
        });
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
