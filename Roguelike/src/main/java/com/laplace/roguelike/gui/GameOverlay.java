package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;

class GameOverlay extends JPanel {
    private final MainFrame frame;
    private final Runnable onClose;

    GameOverlay(MainFrame frame, Runnable onClose) {
        super(new GridBagLayout());
        this.frame = frame;
        this.onClose = onClose;
        setOpaque(false);
        setFocusCycleRoot(true);
        // Intercept clicks outside the content instead of passing them to the room.
        addMouseListener(new MouseAdapter() {});
        registerKeyboardAction(e -> dismiss(), KeyStroke.getKeyStroke("ESCAPE"), WHEN_IN_FOCUSED_WINDOW);
    }

    void open(JComponent content, JComponent focus, JButton primary, JButton close) {
        add(content);
        close.addActionListener(e -> dismiss());
        close.registerKeyboardAction(e -> dismiss(), KeyStroke.getKeyStroke("ENTER"), WHEN_FOCUSED);
        frame.setGlassPane(this);
        frame.getRootPane().setDefaultButton(primary);
        setVisible(true);
        SwingUtilities.invokeLater(() -> {
            if (isShowing()) focus.requestFocus();
        });
    }

    private void dismiss() {
        if (!isVisible()) return;
        setVisible(false);
        frame.getRootPane().setDefaultButton(null);
        frame.setGlassPane(new JPanel());
        onClose.run();
    }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(new Color(5, 7, 15, 185));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    static void message(JComponent source, String title, JComponent body, Runnable onClose) {
        MainFrame frame = (MainFrame) SwingUtilities.getWindowAncestor(source);
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Theme.INK);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)));
        panel.add(DialogStyles.label(title, 22, Theme.GOLD), BorderLayout.NORTH);
        panel.add(body);
        JButton ok = Theme.button("OK", true);
        panel.add(ok, BorderLayout.SOUTH);
        new GameOverlay(frame, onClose).open(panel, ok, ok, ok);
    }
}
