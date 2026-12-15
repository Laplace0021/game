package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.Inventory.InventoryEntry;
import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.Interface.Usable;
import com.laplace.roguelike.Interface.Equipable;

import javax.swing.*;
import java.awt.*;

public class InventoryDialog extends JDialog {
    private Player player;
    private JList<String> itemList;
    private DefaultListModel<String> listModel;
    private JTextArea infoArea;

    public InventoryDialog(Frame parent, Player player) {
        super(parent, "Hero Inventory", true);
        this.player = player;
        setSize(550, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(20, 20, 30));

        JLabel headerLabel = new JLabel("INVENTORY & EQUIPMENT", JLabel.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerLabel.setForeground(new Color(240, 215, 100));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(headerLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.setBackground(new Color(20, 20, 30));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        listModel = new DefaultListModel<>();
        refreshItemList();

        itemList = new JList<>(listModel);
        itemList.setFont(new Font("Monospaced", Font.PLAIN, 13));
        itemList.setBackground(new Color(30, 30, 42));
        itemList.setForeground(Color.WHITE);
        itemList.setSelectionBackground(new Color(70, 70, 110));
        JScrollPane listScroll = new JScrollPane(itemList);
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 110), 1));
        centerPanel.add(listScroll);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(new Color(20, 20, 30));

        infoArea = new JTextArea("Select an item to view details.");
        infoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoArea.setForeground(new Color(210, 210, 220));
        infoArea.setBackground(new Color(15, 15, 22));
        infoArea.setEditable(false);
        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        rightPanel.add(infoScroll, BorderLayout.CENTER);

        itemList.addListSelectionListener(e -> {
            int idx = itemList.getSelectedIndex();
            if (idx >= 0) {
                InventoryEntry entry = player.getInventory().getEntry(idx);
                if (entry != null) {
                    BaseItem item = entry.getItem();
                    infoArea.setText(String.format("Item: %s\nQuantity: %d\n\nDescription:\n%s",
                            item.getName(), entry.getQuantity(), item.getDescription()));
                }
            }
        });

        centerPanel.add(rightPanel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottomPanel.setBackground(new Color(25, 25, 35));

        JButton btnUse = createButton("Use / Equip");
        JButton btnClose = createButton("Close");

        btnUse.addActionListener(e -> {
            int idx = itemList.getSelectedIndex();
            if (idx >= 0) {
                InventoryEntry entry = player.getInventory().getEntry(idx);
                if (entry != null) {
                    BaseItem item = entry.getItem();
                    if (item instanceof Usable usable) {
                        usable.use(player);
                        player.getInventory().reduceItem(item);
                        JOptionPane.showMessageDialog(this, "Used " + item.getName() + " successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshItemList();
                    } else if (item instanceof Equipable equipable) {
                        equipable.equip(player);
                        JOptionPane.showMessageDialog(this, "Equipped " + item.getName() + " successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshItemList();
                    } else {
                        JOptionPane.showMessageDialog(this, "This item cannot be used directly.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        btnClose.addActionListener(e -> dispose());

        bottomPanel.add(btnUse);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void refreshItemList() {
        listModel.clear();
        for (int i = 0; i < player.getInventory().size(); i++) {
            InventoryEntry entry = player.getInventory().getEntry(i);
            if (entry != null && entry.getItem() != null) {
                listModel.addElement(entry.getItem().getName() + " (x" + entry.getQuantity() + ")");
            }
        }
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
