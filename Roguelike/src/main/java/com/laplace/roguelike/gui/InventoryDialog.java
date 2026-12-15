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
    private final DialogStyles.Items items = new DialogStyles.Items("BACKPACK");
    private final JButton action = Theme.button("USE / EQUIP", true);
    private final JButton close = Theme.button("CLOSE", false);

    public InventoryDialog(Frame parent, Player player) {
        super(parent, "Hero Inventory", true);
        this.player = player;
        items.list.addListSelectionListener(e -> inspect());
        action.addActionListener(e -> activate());
        refresh(0);
        DialogStyles.install(this, "INVENTORY", "chest", items,
                items.rows.isEmpty() ? close : items.list, action, close);
    }

    private void refresh(int index) {
        items.rows.clear();
        for (int i = 0; i < player.getInventory().size(); i++) {
            InventoryEntry entry = player.getInventory().getEntry(i);
            items.rows.addElement(entry.getItem().getName() + "  ×" + entry.getQuantity());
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
        action.setEnabled(item instanceof Usable || item instanceof Equipable);
        action.setText(item instanceof Usable ? "USE ITEM" : item instanceof Equipable ? "EQUIP" : "USE / EQUIP");
        items.status.setText(item != null && !action.isEnabled() ? "This item cannot be used directly." : " ");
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
