package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.item.ItemFactory;
import com.laplace.roguelike.enums.ItemRarity;

import javax.swing.*;
import java.awt.*;

public class ShopDialog extends GameOverlay {
    private final Player player;
    private final DialogStyles.Items items;
    private final JButton buy = Theme.button("BUY ITEM", true);
    private final BaseItem[] stock = {
        ItemFactory.ironSword(), ItemFactory.steelArmor(), ItemFactory.mediumPotion()
    };
    private final boolean[] soldOut = new boolean[stock.length];

    public ShopDialog(MainFrame parent, Player player, Runnable onClose) {
        super(parent, onClose);
        this.player = player;
        items = new DialogStyles.Items("FOR SALE", player);
        for (BaseItem item : stock) {
            items.rows.addElement(new DialogStyles.ItemRow(item, getPrice(item) + " G"));
        }
        items.list.addListSelectionListener(e -> inspect());
        items.list.setSelectedIndex(0);
        buy.addActionListener(e -> purchase());
        DialogStyles.install(this, "DUNGEON MERCHANT", "shop", items, items.list,
                buy, Theme.button("EXIT", false));
    }

    private void inspect() {
        items.count.setText(player.getGold() + " GOLD");
        int index = items.list.getSelectedIndex();
        if (index < 0) {
            items.showItem(null, "");
            buy.setEnabled(false);
            items.status.setText(" ");
            return;
        }
        BaseItem item = stock[index];
        int price = getPrice(item);
        items.showItem(item, price + " GOLD");
        String reason = "";
        if (soldOut[index]) {
            reason = "Sold out.";
        } else if (!item.isStackable() && player.getInventory().hasItem(item.getName())) {
            reason = "You already own this item.";
        } else if (player.getGold() < price) {
            reason = "You need " + (price - player.getGold()) + " more gold.";
        }
        items.status.setText(reason.isEmpty() ? " " : reason);
        buy.setEnabled(reason.isEmpty());
    }

    private void purchase() {
        int index = items.list.getSelectedIndex();
        if (index < 0 || !buy.isEnabled()) return;
        BaseItem item = stock[index];
        int price = getPrice(item);
        if (!player.spendGold(price)) {
            inspect();
            return;
        }
        player.getInventory().addItem(item, 1, player);
        if (!item.isStackable()) {
            soldOut[index] = true;
            items.rows.set(index, new DialogStyles.ItemRow(item, "SOLD"));
        }
        inspect();
        items.status.setText("Bought " + item.getName() + " for " + price + " gold.  " + items.status.getText());
        items.list.requestFocusInWindow();
    }

    private int getPrice(BaseItem item) {
        return switch (item.getRarity()) {
            case COMMON -> 30;
            case UNCOMMON -> 60;
            case RARE -> 120;
            case SUPERRARE -> 250;
            case SPECIAL -> 500;
        };
    }
}
