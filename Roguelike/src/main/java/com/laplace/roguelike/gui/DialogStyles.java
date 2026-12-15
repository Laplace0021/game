package com.laplace.roguelike.gui;

import com.laplace.roguelike.item.BaseItem;
import com.laplace.roguelike.entity.Player;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static javax.swing.BorderFactory.*;

final class DialogStyles {
    static final Color PANEL = new Color(0x192135);
    static final Color GOLD = new Color(0xf4d37d);
    static final Color TEXT = new Color(0xfff5df);
    static final Color MUTED = new Color(0xbac6dd);
    static final Color LINE = new Color(0x42506b);
    static final Color SELECTED = new Color(0x35486c);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 15);

    private DialogStyles() {}

    static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.MONOSPACED, Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    static void install(JDialog dialog, String title, String sprite, JComponent content,
                        JComponent focus, JButton primary, JButton close) {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(new Color(0x101523));
        root.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(18, 24, 22, 24)));
        JLabel heading = label(title, 23, GOLD);
        heading.setIcon(new ImageIcon(AssetManager.getImage(sprite)));
        heading.setIconTextGap(16);
        root.add(heading, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        actions.add(close);
        actions.add(primary);
        root.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        close.addActionListener(e -> dialog.dispose());
        close.registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ENTER"),
                JComponent.WHEN_FOCUSED);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.getRootPane().setDefaultButton(primary);
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                focus.requestFocusInWindow();
            }
        });
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(dialog.getOwner());
    }

    record ItemRow(BaseItem item, String tag) {
        @Override public String toString() {
            return item.getName() + "  " + tag;
        }
    }

    static final class Items extends JPanel {
        final DefaultListModel<ItemRow> rows = new DefaultListModel<>();
        final JList<ItemRow> list = new JList<>(rows);
        final JLabel count = label("", 14, GOLD);
        final JLabel status = label(" ", 14, MUTED);
        private final Player player;
        private final JLabel name = label("", 17, TEXT);
        private final JLabel attributes = label("", 13, GOLD);
        private final JLabel art = label("", 15, GOLD);
        private final JLabel stats = label("", 15, TEXT);
        private final JLabel comparison = label("", 15, GOLD);
        private final JTextArea description = new JTextArea();

        Items(String listName, Player player) {
            super(new BorderLayout(0, 10));
            this.player = player;
            setOpaque(false);
            setPreferredSize(new Dimension(756, 332));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel caption = label(listName, 14, MUTED);
            caption.setLabelFor(list);
            top.add(caption, BorderLayout.WEST);
            top.add(count, BorderLayout.EAST);
            add(top, BorderLayout.NORTH);

            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setBackground(PANEL);
            list.setForeground(TEXT);
            list.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            list.setFixedCellHeight(54);
            list.setCellRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean selected, boolean focused) {
                    super.getListCellRendererComponent(list, value, index, selected, focused);
                    setBackground(selected ? new Color(0x2a3a55) : PANEL);
                    ItemRow row = (ItemRow) value;
                    setIcon(ItemVisuals.icon(row.item(), 36));
                    setIconTextGap(12);
                    setForeground(ItemVisuals.color(row.item().getRarity()));
                    getAccessibleContext().setAccessibleName(row + " " + row.item().getRarity());
                    setBorder(createCompoundBorder(createMatteBorder(0, 4, 0, 0, selected ? GOLD : PANEL),
                            createEmptyBorder(0, 12, 0, 12)));
                    return this;
                }
            });
            JScrollPane scroll = new JScrollPane(list);
            scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
                @Override protected void configureScrollBarColors() {
                    trackColor = Theme.INK;
                    thumbColor = LINE;
                    thumbHighlightColor = SELECTED;
                    thumbLightShadowColor = LINE;
                    thumbDarkShadowColor = Theme.INK;
                }

                @Override protected JButton createDecreaseButton(int orientation) {
                    JButton button = new JButton();
                    button.setFocusable(false);
                    button.setVisible(false);
                    button.setPreferredSize(new Dimension(0, 0));
                    return button;
                }

                @Override protected JButton createIncreaseButton(int orientation) {
                    return createDecreaseButton(orientation);
                }
            });
            scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
            scroll.setBorder(createLineBorder(LINE));
            scroll.getViewport().setBackground(PANEL);
            list.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    scroll.setBorder(createLineBorder(GOLD));
                }
                @Override public void focusLost(FocusEvent e) {
                    scroll.setBorder(createLineBorder(LINE));
                }
            });

            JPanel details = new JPanel(new BorderLayout(0, 10));
            details.setBackground(PANEL);
            details.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(14, 16, 12, 16)));
            Box title = Box.createVerticalBox();
            for (JLabel part : new JLabel[]{art, attributes, name, stats}) {
                part.setAlignmentX(CENTER_ALIGNMENT);
                title.add(part);
                title.add(Box.createVerticalStrut(5));
            }
            details.add(title, BorderLayout.NORTH);
            comparison.setHorizontalAlignment(SwingConstants.CENTER);
            comparison.setOpaque(true);
            comparison.setBackground(Theme.INK);
            comparison.setBorder(createEmptyBorder(8, 2, 8, 2));
            details.add(comparison, BorderLayout.SOUTH);
            description.setEditable(false);
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            description.setBackground(PANEL);
            description.setForeground(TEXT);
            description.setFont(BODY);
            description.getAccessibleContext().setAccessibleName("Item description");
            JScrollPane info = new JScrollPane(description);
            info.setBorder(null);
            details.add(info, BorderLayout.CENTER);

            JPanel columns = new JPanel(new GridLayout(1, 2, 14, 0));
            columns.setOpaque(false);
            columns.add(scroll);
            columns.add(details);
            add(columns, BorderLayout.CENTER);
            add(status, BorderLayout.SOUTH);
        }

        void showEmpty() {
            BorderLayout layout = (BorderLayout) getLayout();
            remove(layout.getLayoutComponent(BorderLayout.CENTER));
            JLabel empty = label("Your backpack is empty.", 17, TEXT);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            empty.setOpaque(true);
            empty.setBackground(PANEL);
            empty.setBorder(createLineBorder(LINE));
            add(empty, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        void showItem(BaseItem item, String value) {
            Color color = item == null ? MUTED : ItemVisuals.color(item.getRarity());
            art.setIcon(item == null ? null : ItemVisuals.icon(item, 72));
            name.setForeground(color);
            attributes.setForeground(color);
            stats.setText(item == null ? "" : ItemVisuals.stats(item));
            comparison.setText(item == null ? "" : ItemVisuals.preview(player, item));
            comparison.setVisible(!comparison.getText().isEmpty());
            name.setText(item == null ? "No item selected" : item.getName());
            attributes.setText(item == null ? "" : item.getRarity() + "  /  " + value);
            description.setText(item == null ? "Select an item to see its details." : item.getDescription());
            description.setCaretPosition(0);
        }
    }
}
