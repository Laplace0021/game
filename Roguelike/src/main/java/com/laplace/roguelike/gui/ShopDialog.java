package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.item.ItemFactory;
import com.laplace.roguelike.enums.ItemRarity;

import javax.swing.*;
import java.awt.*;

public class ShopDialog extends JDialog {
    private Player player;
    private JList<String> shopList;
    private DefaultListModel<String> listModel;
    private JTextArea infoArea;
    private BaseItem[] stockItems;
    private boolean[] soldOut;

    public ShopDialog(Frame parent, Player player) {
        super(parent, "Dungeon Merchant", true);
        this.player = player;
        setSize(550, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(20, 20, 30));

        JLabel headerLabel = new JLabel("MYSTICAL MERCHANT SHOP", JLabel.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerLabel.setForeground(new Color(240, 215, 100));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(headerLabel, BorderLayout.NORTH);

        stockItems = new BaseItem[]{
            ItemFactory.ironSword(),
            ItemFactory.steelArmor(),
            ItemFactory.mediumPotion()
        };
        soldOut = new boolean[stockItems.length];

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.setBackground(new Color(20, 20, 30));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        listModel = new DefaultListModel<>();
        for (BaseItem item : stockItems) {
            listModel.addElement(item.getName() + " - " + getPrice(item) + " Gold");
        }

        shopList = new JList<>(listModel);
        shopList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        shopList.setBackground(new Color(30, 30, 42));
        shopList.setForeground(Color.WHITE);
        shopList.setSelectionBackground(new Color(70, 70, 110));
        JScrollPane listScroll = new JScrollPane(shopList);
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 110), 1));
        centerPanel.add(listScroll);

        infoArea = new JTextArea("Select an item to inspect.");
        infoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoArea.setForeground(new Color(210, 210, 220));
        infoArea.setBackground(new Color(15, 15, 22));
        infoArea.setEditable(false);
        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        centerPanel.add(infoScroll);

        shopList.addListSelectionListener(e -> {
            int idx = shopList.getSelectedIndex();
            if (idx >= 0 && idx < stockItems.length) {
                BaseItem item = stockItems[idx];
                infoArea.setText(String.format("Item: %s\nRarity: %s\nPrice: %d Gold\n\nDescription:\n%s",
                        item.getName(), item.getRarity(), getPrice(item), item.getDescription()));
            }
        });

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottomPanel.setBackground(new Color(25, 25, 35));

        JButton btnBuy = createButton("Buy Item");
        JButton btnClose = createButton("Leave Shop");

        btnBuy.addActionListener(e -> {
            int idx = shopList.getSelectedIndex();
            if (idx >= 0 && idx < stockItems.length) {
                BaseItem item = stockItems[idx];
                if (soldOut[idx]) return;
                int price = getPrice(item);
                if (!item.isStackable() && player.getInventory().hasItem(item.getName())) {
                    JOptionPane.showMessageDialog(this, "You already own " + item.getName() + ".", "Already owned", JOptionPane.WARNING_MESSAGE);
                } else if (player.spendGold(price)) {
                    player.getInventory().addItem(item, 1, player);
                    JOptionPane.showMessageDialog(this, "Successfully purchased " + item.getName() + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    if (!item.isStackable()) {
                        soldOut[idx] = true;
                        listModel.set(idx, item.getName() + " - " + price + " Gold (SOLD)");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Not enough Gold!", "Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnClose.addActionListener(e -> dispose());

        bottomPanel.add(btnBuy);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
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

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 55, 80));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 90, 130), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
