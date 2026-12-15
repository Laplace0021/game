package com.laplace.roguelike.gui;

import com.laplace.roguelike.Interface.Equipable;
import com.laplace.roguelike.Interface.Usable;
import com.laplace.roguelike.Inventory.InventoryEntry;
import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.item.HealingPotion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;

import static javax.swing.BorderFactory.*;
import static com.laplace.roguelike.gui.Theme.GOLD;
import static com.laplace.roguelike.gui.Theme.TEXT;

public class InventoryDialog extends JDialog {
    private static final Color INK = new Color(0x100e11), LINE = new Color(0x806a49),
            MUTED = new Color(0xc6b79d);
    private static final int CELL = 76, COLUMNS = 4;
    private final Player player;
    private final DefaultListModel<InventoryEntry> entries = new DefaultListModel<>();
    private final JList<InventoryEntry> bag = new JList<>(entries) {
        @Override protected void processMouseEvent(MouseEvent event) {
            if (event.getID() == MouseEvent.MOUSE_PRESSED) {
                int index = locationToIndex(event.getPoint());
                if (index < 0 || !getCellBounds(index, index).contains(event.getPoint())) return;
            }
            super.processMouseEvent(event);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int rows = getHeight() / CELL;
            g.setColor(new Color(0x4a3d32));
            for (int i = entries.size(); i < rows * COLUMNS; i++) {
                int x = i % COLUMNS * CELL + 3, y = i / COLUMNS * CELL + 3;
                g.drawRect(x, y, CELL - 7, CELL - 7);
                g.setColor(LINE);
                for (int dx : new int[]{0, CELL - 7}) {
                    for (int dy : new int[]{0, CELL - 7}) g.fillRect(x + dx - 1, y + dy - 1, 3, 3);
                }
                g.setColor(new Color(0x4a3d32));
            }
        }
    };
    private final JLabel weapon = label("", 14), armor = label("", 14);
    private final JLabel gold = label("", 15), level = label("", 14), combat = label("", 16);
    private final JProgressBar hp = bar(0xb33c41), xp = bar(0xa37620);
    private final JLabel name = label("", 15), rarity = label("", 13);
    private final JLabel bonus = label("", 14), preview = label("", 14);
    private final JLabel feedback = label("", 13);
    private final JButton action = Theme.button("EQUIP", true);
    private final JButton close = Theme.button("CLOSE", false);

    public InventoryDialog(Frame parent, Player player) {
        super(parent, "Hero Inventory", true);
        this.player = player;
        JPanel root = new JPanel(new BorderLayout(10, 0));
        root.setBackground(INK);
        root.setBorder(createEmptyBorder(10, 10, 10, 10));
        root.add(loadout(), BorderLayout.WEST);
        root.add(backpack(), BorderLayout.CENTER);
        root.add(hero(), BorderLayout.EAST);
        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        close.addActionListener(e -> dispose());
        action.addActionListener(e -> activate());
        getRootPane().setDefaultButton(action);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        close.registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ENTER"), JComponent.WHEN_FOCUSED);
        refresh(0);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(() -> (entries.isEmpty() ? close : bag).requestFocusInWindow());
    }

    private static JLabel label(String text, int size) {
        JLabel label = DialogStyles.label(text, size, TEXT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setAlignmentX(CENTER_ALIGNMENT);
        return label;
    }

    private static JProgressBar bar(int color) {
        JProgressBar bar = new JProgressBar();
        bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            @Override protected Color getSelectionForeground() { return Color.WHITE; }
            @Override protected Color getSelectionBackground() { return TEXT; }
        });
        bar.setBackground(INK);
        bar.setForeground(new Color(color));
        bar.setBorder(createLineBorder(LINE));
        bar.setFont(Theme.bold(13));
        bar.setStringPainted(true);
        return bar;
    }

    private static JPanel panel(String title, int width) {
        JPanel panel = new JPanel(new BorderLayout(0, 12)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                int w = getWidth(), h = getHeight();
                g.setPaint(new GradientPaint(0, 0, new Color(0x292123), w, h, INK));
                g.fillRect(0, 0, w, h);
                g.setColor(LINE);
                g.drawRect(4, 4, w - 9, h - 9);
                g.drawRect(7, 7, w - 15, h - 15);
                g.drawLine(18, 50, w - 18, 50);
                g.setColor(GOLD);
                for (int x : new int[]{6, w - 7}) {
                    for (int y : new int[]{6, h - 7}) {
                        g.drawPolygon(new int[]{x-6,x,x+6,x}, new int[]{y,y-6,y,y+6}, 4);
                        g.fillRect(x-1, y-1, 3, 3);
                    }
                }
                g.dispose();
            }
        };
        panel.setBorder(createEmptyBorder(14, 18, 18, 18));
        panel.setPreferredSize(new Dimension(width, 454));
        JLabel heading = label(title, 20);
        heading.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        heading.setForeground(GOLD);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    private JPanel loadout() {
        JPanel panel = panel("Loadout", 184);
        JPanel slots = new JPanel(new GridLayout(2, 1, 0, 10));
        slots.setOpaque(false);
        slots.add(slot("WEAPON", weapon));
        slots.add(slot("ARMOR", armor));
        panel.add(slots);
        panel.add(close, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel slot(String type, JLabel gear) {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setBackground(INK);
        slot.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(10, 0, 10, 0)));
        JLabel caption = label(type, 13);
        caption.setForeground(MUTED);
        slot.add(caption, BorderLayout.NORTH);
        gear.setVerticalTextPosition(SwingConstants.BOTTOM);
        gear.setHorizontalTextPosition(SwingConstants.CENTER);
        gear.setIconTextGap(10);
        slot.add(gear);
        return slot;
    }

    private JPanel backpack() {
        JPanel panel = panel("Bag", 354);
        bag.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        bag.setVisibleRowCount(-1);
        bag.setFixedCellWidth(CELL);
        bag.setFixedCellHeight(CELL);
        bag.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bag.setBackground(INK);
        bag.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bag.setCellRenderer(new ItemCell());
        bag.setToolTipText("");
        bag.getAccessibleContext().setAccessibleName("Bag");
        bag.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) inspect();
        });
        JScrollPane scroll = new JScrollPane(bag, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        DialogStyles.styleScrollBar(scroll);
        JPanel grid = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        grid.setOpaque(false);
        scroll.setPreferredSize(new Dimension(CELL * COLUMNS + 12, CELL * 4));
        grid.add(scroll);
        panel.add(grid);
        JPanel footer = new JPanel(new GridLayout(2, 1));
        footer.setOpaque(false);
        gold.setForeground(GOLD);
        feedback.setForeground(MUTED);
        footer.add(gold);
        footer.add(feedback);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private class ItemCell extends DefaultListCellRenderer {
        ItemCell() {
            setHorizontalAlignment(CENTER);
            setHorizontalTextPosition(CENTER);
            setVerticalTextPosition(BOTTOM);
        }

        @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, focused);
            InventoryEntry entry = (InventoryEntry) value;
            BaseItem item = entry.getItem();
            Color color = ItemVisuals.color(item.getRarity());
            boolean worn = ItemVisuals.equipped(player, item);
            setText(worn ? "EQUIPPED" : entry.getQuantity() > 1 ? "×" + entry.getQuantity() : "");
            setToolTipText(item.getName());
            setFont(Theme.bold(11));
            setForeground(color);
            setIcon(ItemVisuals.icon(item, 42));
            setBackground(selected ? new Color(0x493720) : INK);
            setBorder(createCompoundBorder(createLineBorder(focused ? LINE : INK, 3),
                    createLineBorder(selected ? GOLD : color.darker(), selected ? 2 : 1)));
            getAccessibleContext().setAccessibleName(item.getName() + " " + item.getRarity() + " " + getText());
            return this;
        }
    }

    private JPanel hero() {
        JPanel panel = panel(player.getName(), 286);
        JPanel stats = new JPanel(new GridLayout(4, 1, 0, 6));
        stats.setOpaque(false);
        stats.add(level);
        stats.add(hp);
        stats.add(xp);
        stats.add(combat);
        JPanel details = new JPanel(new GridLayout(4, 1));
        details.setOpaque(false);
        details.setBorder(createMatteBorder(1, 0, 0, 0, LINE));
        details.add(name);
        details.add(rarity);
        details.add(bonus);
        preview.setForeground(GOLD);
        details.add(preview);
        JPanel body = new JPanel(new GridLayout(2, 1, 0, 12));
        body.setOpaque(false);
        body.add(stats);
        body.add(details);
        panel.add(body);
        panel.add(action, BorderLayout.SOUTH);
        return panel;
    }

    private void updateSlot(JLabel slot, BaseItem item) {
        slot.setIcon(item == null ? null : ItemVisuals.icon(item, 72));
        slot.setText(item == null ? "Empty" : item.getName());
        slot.setForeground(item == null ? MUTED : ItemVisuals.color(item.getRarity()));
    }

    private void refresh(int index) {
        updateSlot(weapon, player.getEquippedSword());
        updateSlot(armor, player.getEquippedArmor());
        level.setText("LEVEL " + player.getLevel());
        hp.setMaximum(player.getMaxHp());
        hp.setValue(player.getHp());
        hp.setString("HP   " + player.getHp() + " / " + player.getMaxHp());
        xp.setMaximum(player.getRequiredExp());
        xp.setValue(player.getExp());
        xp.setString("EXP   " + player.getExp() + " / " + player.getRequiredExp());
        combat.setText("ATK " + player.getAtk() + "    DEF " + player.getDef());
        gold.setText(player.getGold() + " GOLD");
        entries.clear();
        for (int i = 0; i < player.getInventory().size(); i++) entries.addElement(player.getInventory().getEntry(i));
        if (entries.isEmpty()) {
            inspect();
            close.requestFocusInWindow();
        } else {
            bag.setSelectedIndex(Math.min(index, entries.size() - 1));
            bag.ensureIndexIsVisible(bag.getSelectedIndex());
            bag.requestFocusInWindow();
        }
    }

    private void inspect() {
        feedback.setText(entries.isEmpty() ? "Your bag is empty" : " ");
        InventoryEntry entry = bag.getSelectedValue();
        BaseItem item = entry == null ? null : entry.getItem();
        name.setText(item == null ? "No item selected" : item.getName());
        name.setToolTipText(item == null ? null : item.getDescription());
        name.setFont(Theme.bold(name.getText().length() > 26 ? 13 : 15));
        rarity.setText(item == null ? "" : item.getRarity().toString());
        rarity.setForeground(item == null ? MUTED : ItemVisuals.color(item.getRarity()));
        String stats = item == null ? "" : ItemVisuals.stats(item);
        if (bonus.getFontMetrics(bonus.getFont()).stringWidth(stats) > 250) {
            stats = "<html><center>" + stats.replaceFirst("  ", "<br>") + "</center></html>";
        }
        bonus.setText(stats);
        preview.setText(item == null ? "" : ItemVisuals.preview(player, item));
        boolean full = item instanceof HealingPotion && player.getHp() >= player.getMaxHp();
        boolean equipped = ItemVisuals.equipped(player, item);
        action.setEnabled(!full && !equipped && (item instanceof Usable || item instanceof Equipable));
        action.setText(equipped ? "EQUIPPED" : full ? "HP FULL" : item instanceof Equipable ? "EQUIP"
                : item instanceof Usable ? "USE ITEM" : item == null ? "USE / EQUIP" : "PASSIVE");
    }

    private void activate() {
        int index = bag.getSelectedIndex();
        if (index < 0 || !action.isEnabled()) return;
        BaseItem item = entries.get(index).getItem();
        String message;
        if (item instanceof Usable usable) {
            usable.use(player);
            player.getInventory().reduceItem(item);
            message = "Used " + item.getName();
        } else if (item instanceof Equipable equipable) {
            equipable.equip(player);
            message = "Equipped " + item.getName();
        } else {
            return;
        }
        refresh(index);
        feedback.setText(message);
    }
}
