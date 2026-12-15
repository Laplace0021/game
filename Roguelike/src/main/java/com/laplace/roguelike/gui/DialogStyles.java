package com.laplace.roguelike.gui;

import com.laplace.roguelike.item.BaseItem;

import javax.swing.*;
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

    static final class Items extends JPanel {
        final DefaultListModel<String> rows = new DefaultListModel<>();
        final JList<String> list = new JList<>(rows);
        final JLabel count = label("", 14, GOLD);
        final JLabel status = label(" ", 14, MUTED);
        private final JLabel name = label("", 17, TEXT);
        private final JLabel attributes = label("", 14, GOLD);
        private final JTextArea description = new JTextArea();

        Items(String listName) {
            super(new BorderLayout(0, 12));
            setOpaque(false);
            setPreferredSize(new Dimension(604, 278));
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
            list.setFixedCellHeight(44);
            list.setCellRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean selected, boolean focused) {
                    super.getListCellRendererComponent(list, value, index, selected, focused);
                    setBackground(selected ? SELECTED : PANEL);
                    setForeground(selected ? GOLD : TEXT);
                    setBorder(createCompoundBorder(createMatteBorder(0, 4, 0, 0, selected ? GOLD : PANEL),
                            createEmptyBorder(0, 12, 0, 12)));
                    return this;
                }
            });
            JScrollPane scroll = new JScrollPane(list);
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

            JPanel details = new JPanel(new BorderLayout(0, 14));
            details.setBackground(PANEL);
            details.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(18, 18, 18, 18)));
            JPanel title = new JPanel(new GridLayout(2, 1, 0, 6));
            title.setOpaque(false);
            title.add(name);
            title.add(attributes);
            details.add(title, BorderLayout.NORTH);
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
            name.setText(item == null ? "No item selected" : item.getName());
            attributes.setText(item == null ? "" : item.getRarity() + "  /  " + value);
            description.setText(item == null ? "Select an item to see its details." : item.getDescription());
            description.setCaretPosition(0);
        }
    }
}
