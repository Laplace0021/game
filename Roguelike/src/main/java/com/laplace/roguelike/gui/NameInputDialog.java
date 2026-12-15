package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;

import static com.laplace.roguelike.gui.DialogStyles.*;

public class NameInputDialog extends JDialog {
    private String playerName;

    public NameInputDialog(Frame parent) {
        super(parent, "Enter Hero Name", true);
        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.setOpaque(false);
        JTextField field = new JTextField(24);
        field.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(GOLD);
        field.setSelectionColor(SELECTED);
        field.setSelectedTextColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GOLD),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel caption = label("HERO NAME", 14, MUTED);
        caption.setLabelFor(field);
        JLabel hint = label("Press Enter to begin or Esc to go back.", 13, MUTED);
        form.add(caption, BorderLayout.NORTH);
        form.add(field, BorderLayout.CENTER);
        form.add(hint, BorderLayout.SOUTH);

        JButton start = Theme.button("BEGIN ADVENTURE", true);
        start.addActionListener(e -> {
            String text = field.getText().trim();
            if (text.isEmpty()) {
                hint.setText("Enter a name to begin.");
                hint.setForeground(GOLD);
                field.requestFocusInWindow();
                return;
            }
            playerName = text;
            dispose();
        });
        install(this, "NAME YOUR HERO", "player", form, field, start, Theme.button("CANCEL", false));
        setResizable(false);
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isConfirmed() {
        return playerName != null;
    }
}
