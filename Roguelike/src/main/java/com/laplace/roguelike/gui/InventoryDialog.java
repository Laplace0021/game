package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.Inventory.InventoryEntry;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.Interface.Usable;
import com.laplace.roguelike.Interface.Equipable;

import javax.swing.*;
import java.awt.*;

public class InventoryDialog extends JDialog {
    private final Player player;
    private final DialogStyles.Items items;
    private final JButton action = Theme.button("USE / EQUIP", true);
    private final JButton close = Theme.button("CLOSE", false);

    private final JLabel weapon = slot();
    private final JLabel armor = slot();

    private static JLabel slot() {
        JLabel label = DialogStyles.label("", 14, DialogStyles.MUTED);
        label.setOpaque(true);
        label.setBackground(DialogStyles.PANEL);
        label.setIconTextGap(12);
        label.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return label;
    }

    private static void updateSlot(JLabel slot, String type, BaseItem item) {
        slot.setIcon(item == null ? null : ItemVisuals.icon(item, 40));
        slot.setForeground(item == null ? DialogStyles.MUTED : ItemVisuals.color(item.getRarity()));
        slot.setText(type + "   " + (item == null ? "— Empty" : item.getName() + "   " + ItemVisuals.stats(item)));
    }

    public InventoryDialog(Frame parent, Player player) {
        super(parent, "Hero Inventory", true);
        this.player = player;
        items = new DialogStyles.Items("BACKPACK", player);
        items.list.addListSelectionListener(e -> inspect());
        action.addActionListener(e -> activate());
        JPanel equipment = new JPanel(new GridLayout(1, 2, 14, 0));
        equipment.setOpaque(false);
        equipment.setPreferredSize(new Dimension(756, 58));
        equipment.add(weapon);
        equipment.add(armor);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(equipment, BorderLayout.NORTH);
        content.add(items, BorderLayout.CENTER);
        refresh(0);
        DialogStyles.install(this, "INVENTORY", "chest", content,
                items.rows.isEmpty() ? close : items.list, action, close);
    }

    private void refresh(int index) {
        updateSlot(weapon, "WEAPON", player.getEquippedSword());
        updateSlot(armor, "ARMOR", player.getEquippedArmor());
        items.rows.clear();
        for (int i = 0; i < player.getInventory().size(); i++) {
            InventoryEntry entry = player.getInventory().getEntry(i);
            BaseItem item = entry.getItem();
            String tag = ItemVisuals.equipped(player, item) ? "EQUIPPED" : "×" + entry.getQuantity();
            items.rows.addElement(new DialogStyles.ItemRow(item, tag));
        }
        int size = items.rows.size();
        items.count.setText(size + (size == 1 ? " SLOT USED" : " SLOTS USED"));
        if (size == 0) {
            items.showEmpty();
            action.setEnabled(false);
            close.requestFocusInWindow();
        } else {
            int selected = Math.min(index, size - 1);
            items.list.setSelectedIndex(selected);
            items.list.ensureIndexIsVisible(selected);
            items.list.requestFocusInWindow();
        }
    }

    private void inspect() {
        InventoryEntry entry = player.getInventory().getEntry(items.list.getSelectedIndex());
        BaseItem item = entry == null ? null : entry.getItem();
        items.showItem(item, entry == null ? "" : "QTY " + entry.getQuantity());
        if (entry != null) items.list.ensureIndexIsVisible(items.list.getSelectedIndex());
        if (ItemVisuals.equipped(player, item)) {
            action.setText("EQUIPPED");
            action.setEnabled(false);
            items.status.setText(" ");
            return;
        }
        action.setEnabled(item instanceof Usable || item instanceof Equipable);
        action.setText(item instanceof Usable ? "USE ITEM" : item instanceof Equipable ? "EQUIP" : "USE / EQUIP");
        items.status.setText(item != null && !action.isEnabled() ? "Passive bonus already applied." : " ");
    }

    private void activate() {
        int index = items.list.getSelectedIndex();
        InventoryEntry entry = player.getInventory().getEntry(index);
        if (entry == null) return;
        BaseItem item = entry.getItem();
        String message;
        if (item instanceof Usable usable) {
            usable.use(player);
            player.getInventory().reduceItem(item);
            message = "Used " + item.getName() + ".";
        } else if (item instanceof Equipable equipable) {
            equipable.equip(player);
            message = "Equipped " + item.getName() + ".";
        } else {
            return;
        }
        refresh(index);
        items.status.setText(message);
    }
}
