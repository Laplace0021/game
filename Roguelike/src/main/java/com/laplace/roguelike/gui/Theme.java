package com.laplace.roguelike.gui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.image.BufferedImage;

final class Theme {
    static final Color INK = new Color(0x101523), PANEL = new Color(0x192135),
            GOLD = new Color(0xf4d37d), TEXT = new Color(0xf3ecdb), EDGE = new Color(0x48516a);

    static Font bold(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                ButtonModel model = getModel();
                Color fill = primary ? GOLD : PANEL;
                if (model.isPressed()) fill = fill.darker();
                else if (model.isRollover()) fill = fill.brighter();
                int w = getWidth(), h = getHeight();
                g.setColor(isEnabled() ? fill : INK);
                g.fillRect(0, 0, w, h);
                g.setColor(isEnabled() && (primary || model.isRollover()) ? GOLD : EDGE);
                g.drawRect(0, 0, w - 1, h - 1);
                if (hasFocus()) {
                    g.setColor(primary ? INK : Color.WHITE);
                    g.drawRect(3, 3, w - 7, h - 7);
                }
                super.paintComponent(g);
            }
        };
        button.setUI(new BasicButtonUI() {
            @Override protected void paintText(Graphics g, AbstractButton b, Rectangle bounds, String label) {
                g.setColor(b.isEnabled() ? b.getForeground() : new Color(0x949db5));
                g.drawString(label, bounds.x, bounds.y + g.getFontMetrics().getAscent());
            }
        });
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setForeground(primary ? INK : TEXT);
        button.setFont(bold(14));
        button.setBorder(BorderFactory.createEmptyBorder(13, 22, 13, 22));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JPanel header(String title, JLabel status) {
        JPanel bar = new JPanel(new BorderLayout(18, 0));
        bar.setBackground(INK);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, EDGE),
                BorderFactory.createEmptyBorder(17, 24, 17, 24)));
        JLabel heading = new JLabel(title);
        heading.setForeground(GOLD);
        heading.setFont(bold(20));
        status.setFont(bold(14));
        status.setForeground(TEXT);
        status.setHorizontalAlignment(SwingConstants.RIGHT);
        bar.add(heading, BorderLayout.WEST);
        bar.add(status);
        return bar;
    }

    static JPanel actions() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        row.setBackground(INK);
        row.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, EDGE));
        return row;
    }

    static JScrollPane journal(JTextArea log) {
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        log.setForeground(TEXT);
        log.setBackground(PANEL);
        log.setEditable(false);
        log.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) {
                SwingUtilities.invokeLater(() -> log.setCaretPosition(log.getDocument().getLength()));
            }
            public void removeUpdate(javax.swing.event.DocumentEvent event) {}
            public void changedUpdate(javax.swing.event.DocumentEvent event) {}
        });
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JScrollPane scroll = new JScrollPane(log);
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = EDGE;
                trackColor = INK;
            }
            private JButton spacer() {
                JButton spacer = new JButton();
                spacer.setPreferredSize(new Dimension());
                return spacer;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return spacer(); }
            @Override protected JButton createIncreaseButton(int orientation) { return spacer(); }
        });
        scroll.setPreferredSize(new Dimension(650, 106));
        scroll.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, GOLD));
        return scroll;
    }

    static void sprite(Graphics2D g, BufferedImage image, int x, int base) {
        if (image == null) return;
        int scale = image.getHeight() > 72 ? 1 : 2;
        int w = image.getWidth() * scale, h = image.getHeight() * scale;
        g.setColor(new Color(0, 0, 0, 105));
        g.fillOval(x - w / 2, base - 10, w, 19);
        g.drawImage(image, x - w / 2, base - h, w, h, null);
    }

    static void badge(Graphics2D g, String text, int x, int y, Color color) {
        g.setFont(bold(15));
        int w = g.getFontMetrics().stringWidth(text);
        g.setColor(INK);
        g.fillRect(x - w / 2 - 14, y, w + 28, 34);
        g.setColor(color);
        g.drawString(text, x - w / 2, y + 22);
    }
}
