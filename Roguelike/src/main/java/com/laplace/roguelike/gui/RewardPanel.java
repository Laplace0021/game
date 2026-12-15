package com.laplace.roguelike.gui;

import com.laplace.roguelike.core.RewardManager.Drop;
import com.laplace.roguelike.core.RewardManager.Reward;
import com.laplace.roguelike.item.BaseItem;

import javax.swing.*;
import java.awt.*;

final class RewardPanel extends JPanel {
    private RewardPanel(String title, Reward reward) {
        super(new BorderLayout(18, 0));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JPanel summary = new JPanel(new GridLayout(2, 1, 0, 6));
        summary.setOpaque(false);
        summary.add(DialogStyles.label(title, 15, Theme.TEXT));
        String amounts = "+" + reward.gold() + " GOLD";
        if (reward.exp() > 0) amounts += "   +" + reward.exp() + " EXP";
        summary.add(DialogStyles.label(amounts, 17, Theme.GOLD));
        add(summary, BorderLayout.WEST);

        JPanel loot = new JPanel(new GridLayout(1, 0, 10, 0));
        loot.setOpaque(false);
        for (Drop drop : reward.drops()) loot.add(itemCard(drop));
        add(loot, BorderLayout.CENTER);
        if (reward.levels() > 0) {
            add(DialogStyles.label("LV +" + reward.levels(), 16, new Color(0x73e3bf)), BorderLayout.EAST);
        }
    }

    private static JPanel itemCard(Drop drop) {
        BaseItem item = drop.item();
        Color color = ItemVisuals.color(item.getRarity());
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Theme.INK);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, color),
                BorderFactory.createEmptyBorder(6, 10, 6, 6)));
        card.add(new JLabel(ItemVisuals.icon(item, 48)), BorderLayout.WEST);
        JPanel detail = new JPanel(new GridLayout(2, 1));
        detail.setOpaque(false);
        detail.add(DialogStyles.label(item.getName(), 13, color));
        String note = drop.convertedGold() > 0 ? "Duplicate → " + drop.convertedGold() + " G included"
                : item.getRarity().toString();
        detail.add(DialogStyles.label(note, 12, DialogStyles.MUTED));
        card.add(detail);
        return card;
    }

    static void showIn(JPanel container, String title, Reward reward) {
        container.add(new RewardPanel(title, reward), BorderLayout.SOUTH);
        container.revalidate();
        container.repaint();
    }
}
