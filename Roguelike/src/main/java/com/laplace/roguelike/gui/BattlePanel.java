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

    private static final Color HERO = new Color(0x73e3bf);
    private static final Color FOE = new Color(0xff9086);
    private int hitFrame = 42;
    private boolean hitEnemy;
    private int damage;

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

                DungeonBackground.paint(g2, w, h, room);

                int base = Math.min(h - 18, Math.max(278, h * 4 / 5));
                int left = w / 2 - w / 5, right = w / 2 + w / 5;
                int recoil = Math.max(0, 12 - hitFrame);
                int dash = recoil * 7;
                int shake = recoil * (hitFrame % 2 == 0 ? 1 : -1);
                int heroX = left + playerAnimOffset + (hitEnemy ? dash : shake);
                int foeX = right + (hitEnemy ? shake : -dash);
                fighter(g2, playerSprite, heroX, base);
                if (enemy.isAlive() || (hitEnemy && hitFrame < 8)) {
                    fighter(g2, enemySprite, foeX, base);
                }
                if (renderAnimTimer.isRunning()) {
                    paintHit(g2, hitEnemy ? right : left, base - 78);
                }

                int width = Math.min(360, w / 2 - 115);
                health(g2, "HERO", player.getHp(), player.getMaxHp(), 20, width, HERO);
                health(g2, getEnemyDisplayName(), enemy.getHp(), enemy.getMaxHp(), w - width - 20, width, FOE);
                Theme.badge(g2, battleFinished ? "BATTLE OVER" : isPlayerTurn ? "YOUR TURN" : "ENEMY TURN",
                        w / 2, 31, Theme.GOLD);
            }
        };
        arenaPanel.setPreferredSize(new Dimension(650, 320));
        arenaPanel.setBorder(BorderFactory.createLineBorder(Theme.EDGE, 1));
        centerPanel.add(arenaPanel, BorderLayout.CENTER);

        renderAnimTimer = new Timer(16, e -> {
            if (++hitFrame >= 42) renderAnimTimer.stop();
            arenaPanel.repaint();
        });

        // Log Area
        logArea = new JTextArea("BATTLE LOG\n" +
                (enemy instanceof Mimic mimic && mimic.isHidden()
                        ? "A treasure chest sits in the chamber...\n"
                        : "Encountered " + enemy.getName() + "!\n") +
                "Prepare for battle. Choose your action.\n");
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Action Panel
        JPanel bottomPanel = Theme.actions();
        JButton btnAttack = Theme.button("ATTACK", true);
        JButton btnCharacter = Theme.button("CHARACTER", false);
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
                        double progress = Math.max(0, step - 12) / 8.0;
                        playerAnimOffset = -Math.min(12, step) + (int) (96 * progress * progress);
                        arenaPanel.repaint();
                    }
                    else {
                        playerAnimOffset = 0;
                        animTimer.stop();
                        isAnimating = false;

                        // Player attacks enemy
                        int dmg = BattleManager.resolvePlayerAttack(player, enemy);
                        logArea.append("You attacked " + getEnemyDisplayName() + " for " + dmg + " damage!\n");
                        startHit(dmg, true);

                        if (!enemy.isAlive()) {
                            battleFinished = true;
                            isPlayerTurn = false;
                            logArea.append(getEnemyDisplayName() + " was defeated! You won the battle.\n");
                            grantRoomReward(centerPanel, floor);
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
                                startHit(enemyDmg, false);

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

        btnCharacter.addActionListener(e -> {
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
        bottomPanel.add(btnCharacter);
        bottomPanel.add(Theme.logButton(logArea));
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
        if (enemy instanceof Mimic mimic && mimic.isHidden()) return "Treasure Chest";
        return enemy.getName();
    }

    private void fighter(Graphics2D g, BufferedImage image, int x, int base) {
        int scale = image.getHeight() > 72 ? 2 : 3;
        int width = image.getWidth() * scale, height = image.getHeight() * scale;
        g.setColor(new Color(0, 0, 0, 120));
        g.fillOval(x - width / 2, base - 15, width, 23);
        g.drawImage(image, x - width / 2, base - height, width, height, null);
    }

    private void health(Graphics2D g, String name, int hp, int max, int x, int width, Color color) {
        g.setColor(Theme.INK);
        g.fillRect(x, 18, width, 60);
        g.setColor(Theme.EDGE);
        g.drawRect(x, 18, width, 60);
        g.setColor(color);
        g.setFont(Theme.bold(16));
        g.drawString(name.toUpperCase(Locale.ROOT), x + 12, 41);
        String value = Math.max(0, hp) + "/" + max + " HP";
        g.setColor(Theme.TEXT);
        g.setFont(Theme.bold(15));
        g.drawString(value, x + width - 12 - g.getFontMetrics().stringWidth(value), 41);

        int track = width - 24;
        int fill = (int) (track * Math.clamp((double) hp / max, 0, 1));
        g.setColor(Theme.EDGE);
        g.fillRect(x + 12, 50, track, 16);
        g.setColor(color);
        g.fillRect(x + 12, 50, fill, 16);
        g.setColor(color.darker());
        g.fillRect(x + 12, 62, fill, 4);
        g.setColor(new Color(255, 255, 255, 95));
        g.fillRect(x + 12, 50, fill, 3);
        g.setColor(new Color(0, 0, 0, 70));
        for (int i = 1; i < 10; i++) g.fillRect(x + 12 + track * i / 10, 50, 2, 16);
    }

    private void startHit(int amount, boolean targetEnemy) {
        damage = amount;
        hitEnemy = targetEnemy;
        hitFrame = 0;
        renderAnimTimer.restart();
    }

    private void paintHit(Graphics2D graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        Color accent = hitEnemy ? Theme.GOLD : FOE;
        g.translate(x, y);
        if (hitFrame < 14) {
            g.setComposite(AlphaComposite.SrcOver.derive(1 - hitFrame / 14f));
            int direction = hitEnemy ? 1 : -1;
            int reach = 54 + hitFrame * 4;
            g.setColor(accent);
            for (int i = 0; i < 12; i++) {
                double angle = Math.PI * i / 6;
                int r = reach + i % 3 * 13;
                g.fillRect((int) (r * Math.cos(angle)), (int) (r * Math.sin(angle)), 7, 7);
            }
            g.fillPolygon(new int[]{-direction * reach, -direction * 16, direction * reach, direction * 16},
                    new int[]{reach, -6, -reach, 6}, 4);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(7));
            g.drawLine(-direction * reach, reach, direction * reach, -reach);
        }
        g.setComposite(AlphaComposite.SrcOver.derive(Math.min(1, (42 - hitFrame) / 14f)));
        g.setFont(Theme.bold(32));
        String text = "-" + damage;
        int tx = (hitEnemy ? -90 : 90) - g.getFontMetrics().stringWidth(text) / 2;
        int ty = -42 - hitFrame;
        g.setColor(Theme.INK);
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dy = -2; dy <= 2; dy += 2) g.drawString(text, tx + dx, ty + dy);
        }
        g.setColor(accent);
        g.drawString(text, tx, ty);
        g.dispose();
    }

    private void grantRoomReward(JPanel centerPanel, int floor) {
        if (rewardGranted) return;
        if (room instanceof EnemyRoom) {
            RewardPanel.showIn(centerPanel, "BATTLE REWARDS", RewardManager.giveEnemyRoomReward(player, floor));
            logArea.append("You received the monster-room reward.\n");
        } else if (room instanceof TreasureRoom) {
            RewardPanel.showIn(centerPanel, "MIMIC REWARDS",
                    RewardManager.giveTreasureRoomReward(player, floor, true));
            logArea.append("You claimed the treasure.\n");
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
