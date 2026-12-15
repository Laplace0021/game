package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Boss;
import com.laplace.roguelike.entity.Mimic;
import com.laplace.roguelike.core.BattleManager;
import com.laplace.roguelike.core.RewardManager;
import com.laplace.roguelike.room.BossRoom;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.room.TreasureRoom;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BattlePanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private com.laplace.roguelike.entity.Enemy enemy;
    private JLabel statusLabel;
    private JTextArea logArea;
    private Timer animTimer;
    private Timer renderAnimTimer;
    private Timer enemyTurnTimer;
    private Room room;
    private boolean battleFinished;
    private boolean rewardGranted;

    private int playerAnimOffset = 0;
    private boolean isAnimating = false;
    private boolean isPlayerTurn = true;

    private BufferedImage playerSprite;
    private BufferedImage enemySprite;
    private JPanel arenaPanel;

    // Floating damage numbers list
    private List<DamageText> damageTexts = new ArrayList<>();

    private static class DamageText {
        String text;
        int x, y;
        Color color;
        int alpha = 255;
        int life = 48;

        DamageText(String text, int x, int y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }

        boolean update() {
            y -= 1;
            life--;
            alpha = Math.max(0, (int)(255 * ((double)life / 48)));
            return life <= 0;
        }
    }

    public BattlePanel(MainFrame mainFrame, Player player, com.laplace.roguelike.entity.Enemy enemy, Room room, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.enemy = enemy;
        this.room = room;

        setLayout(new BorderLayout());
        setBackground(Theme.INK);

        playerSprite = AssetManager.getImage("player");
        enemySprite = AssetManager.getImage(getEnemySpriteKey());

        // Top Status Bar
        statusLabel = new JLabel();
        updateStatus();
        add(Theme.header("BATTLE   /   " + floor + " · " + section, statusLabel), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Theme.INK);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        arenaPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                PixelArt.applyHints(g2);

                int w = getWidth();
                int h = getHeight();

                DungeonBackground.paint(g2, w, h);

                int base = h / 2 + 72;
                int left = w / 2 - 155, right = w / 2 + 155;
                Theme.sprite(g2, playerSprite, left + playerAnimOffset, base);
                health(g2, "HERO", player.getHp(), player.getMaxHp(), left, base, new Color(0x73e3bf));
                if (enemy.isAlive()) {
                    Theme.sprite(g2, enemySprite, right, base);
                    health(g2, getEnemyDisplayName(), enemy.getHp(), enemy.getMaxHp(), right, base, new Color(0xff9086));
                }

                // Render Floating Damage Numbers
                synchronized (damageTexts) {
                    for (DamageText dt : damageTexts) {
                        g2.setColor(new Color(dt.color.getRed(), dt.color.getGreen(), dt.color.getBlue(), dt.alpha));
                        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                        g2.drawString(dt.text, dt.x - g2.getFontMetrics().stringWidth(dt.text) / 2, dt.y);
                    }
                }

                Theme.badge(g2, battleFinished ? "BATTLE OVER" : isPlayerTurn ? "YOUR TURN" : "ENEMY TURN",
                        w / 2, 22, Theme.GOLD);
            }
        };
        arenaPanel.setPreferredSize(new Dimension(650, 320));
        arenaPanel.setBorder(BorderFactory.createLineBorder(Theme.EDGE, 1));
        centerPanel.add(arenaPanel, BorderLayout.CENTER);

        // Animation Loop for Damage Numbers (~60 FPS)
        renderAnimTimer = new Timer(16, e -> {
            synchronized (damageTexts) {
                damageTexts.removeIf(DamageText::update);
            }
            arenaPanel.repaint();
        });
        renderAnimTimer.start();

        // Log Area
        logArea = new JTextArea("BATTLE LOG\n" +
                (enemy instanceof Mimic mimic && mimic.isHidden()
                        ? "A treasure chest sits in the chamber...\n"
                        : "Encountered " + enemy.getName() + "!\n") +
                "Prepare for battle. Choose your action.\n");
        centerPanel.add(Theme.journal(logArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Action Panel
        JPanel bottomPanel = Theme.actions();
        JButton btnAttack = Theme.button("ATTACK", true);
        JButton btnInventory = Theme.button("INVENTORY", false);
        JButton btnRun = Theme.button(room instanceof BossRoom ? "FINISH DUNGEON" : "CONTINUE", true);
        btnRun.setEnabled(false);

        btnAttack.addActionListener(e -> {
            if (!isPlayerTurn || isAnimating || battleFinished || !enemy.isAlive()) return;

            isAnimating = true;
            animTimer = new Timer(25, new java.awt.event.ActionListener() {
                int step = 0;
                @Override
                public void actionPerformed(java.awt.event.ActionEvent ev) {
                    step++;
                    if (step <= 20) {
                        double progress = step <= 10 ? step / 10.0 : (20 - step) / 10.0;
                        double eased = progress * progress * (3 - 2 * progress);
                        playerAnimOffset = (int) Math.round(40 * eased);
                        arenaPanel.repaint();
                    }
                    else {
                        playerAnimOffset = 0;
                        animTimer.stop();
                        isAnimating = false;

                        // Player attacks enemy
                        int dmg = BattleManager.resolvePlayerAttack(player, enemy);
                        logArea.append("You attacked " + enemy.getName() + " for " + dmg + " damage!\n");
                        addDamageText(dmg, true);

                        if (!enemy.isAlive()) {
                            battleFinished = true;
                            isPlayerTurn = false;
                            logArea.append(enemy.getName() + " was defeated! You won the battle.\n");
                            grantRoomReward(floor);
                            btnRun.setEnabled(true);
                            btnRun.requestFocusInWindow();
                            btnAttack.setEnabled(false);
                        } else {
                            // Enemy Counter Attack
                            isPlayerTurn = false;
                            enemyTurnTimer = new Timer(800, act -> {
                                boolean mimicAmbush = enemy instanceof Mimic mimic && mimic.isHidden();
                                int enemyDmg = BattleManager.resolveEnemyAttack(enemy, player);
                                if (mimicAmbush) {
                                    enemySprite = AssetManager.getImage(getEnemySpriteKey());
                                    logArea.append("The chest reveals itself as a Mimic and ambushes you for "
                                            + enemyDmg + " damage!\n");
                                } else {
                                    logArea.append(enemy.getName() + " counter-attacked you for " + enemyDmg + " damage!\n");
                                }
                                addDamageText(enemyDmg, false);

                                updateStatus();
                                repaint();

                                if (!player.isAlive()) {
                                    battleFinished = true;
                                    btnAttack.setEnabled(false);
                                    btnRun.setEnabled(false);
                                    JOptionPane.showMessageDialog(BattlePanel.this, "You were slain...", "Game Over", JOptionPane.ERROR_MESSAGE);
                                    mainFrame.showMenuPanel();
                                } else {
                                    isPlayerTurn = true;
                                }
                                ((Timer) act.getSource()).stop();
                            });
                            enemyTurnTimer.setRepeats(false);
                            enemyTurnTimer.start();
                        }
                        updateStatus();
                        repaint();
                    }
                }
            });
            animTimer.start();
        });

        btnInventory.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
        });

        btnRun.addActionListener(e -> {
            if (!battleFinished || enemy.isAlive() || !player.isAlive()) return;
            if (room instanceof BossRoom) {
                JOptionPane.showMessageDialog(BattlePanel.this, "Dungeon Cleared!", "Victory", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.showMenuPanel();
                return;
            }
            int nextSection = section + 1;
            int nextFloor = floor;
            int maxSec = (floor == 1) ? 6 : (floor == 2) ? 7 : 8;
            if (nextSection > maxSec) {
                nextSection = 1;
                nextFloor++;
            }
            if (nextFloor > 3) mainFrame.showMenuPanel();
            else mainFrame.showRoomSelection(player, nextFloor, nextSection, clearance + 1);
        });

        bottomPanel.add(btnAttack);
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnRun);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getEnemySpriteKey() {
        if (enemy instanceof Mimic mimic) return mimic.isHidden() ? "chest" : "mimic";
        if (enemy instanceof Boss) return "boss";
        return switch (enemy.getName().toLowerCase(Locale.ROOT)) {
            case "slime" -> "slime";
            case "skeleton" -> "skeleton";
            case "spider" -> "spider";
            case "goblin" -> "goblin";
            case "zombie" -> "zombie";
            default -> "monster";
        };
    }

    private String getEnemyDisplayName() {
        if (enemy instanceof Mimic mimic && mimic.isHidden()) return "Suspicious Chest";
        return enemy.getName();
    }

    private void health(Graphics2D g, String name, int hp, int max, int x, int base, Color color) {
        Theme.badge(g, name + "   " + Math.max(0, hp) + "/" + max, x, base + 18, color);
        g.setColor(Theme.INK);
        g.fillRect(x - 85, base + 57, 170, 8);
        g.setColor(color);
        g.fillRect(x - 85, base + 57, 170 * Math.max(0, hp) / max, 8);
    }

    private void addDamageText(int damage, boolean targetEnemy) {
        if (arenaPanel == null) return;
        int width = arenaPanel.getWidth();
        int height = arenaPanel.getHeight();
        int center = width / 2 + (targetEnemy ? 155 : -155 + playerAnimOffset);
        Color color = targetEnemy ? new Color(255, 95, 85) : new Color(255, 220, 100);
        synchronized (damageTexts) {
            damageTexts.add(new DamageText("-" + damage, center, height / 2 - 32, color));
        }
    }

    private void grantRoomReward(int floor) {
        if (rewardGranted) return;
        if (room instanceof EnemyRoom) {
            RewardManager.giveEnemyRoomReward(player, floor);
            logArea.append("You received the monster-room reward.\n");
        } else if (room instanceof TreasureRoom) {
            RewardManager.giveTreasureRoomReward(player, floor, true);
            logArea.append("You claimed the mimic's treasure.\n");
        } else if (room instanceof BossRoom) {
            logArea.append("The path out of the dungeon is open.\n");
        }
        rewardGranted = true;
        updateStatus();
    }

    @Override
    public void removeNotify() {
        if (renderAnimTimer != null) renderAnimTimer.stop();
        if (animTimer != null) animTimer.stop();
        if (enemyTurnTimer != null) enemyTurnTimer.stop();
        super.removeNotify();
    }

    private String getStatusText() {
        return String.format("%s    HP %d/%d    ATK %d    DEF %d    GOLD %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getAtk(), player.getDef(), player.getGold());
    }
}
