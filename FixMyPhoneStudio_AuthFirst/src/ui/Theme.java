package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

// Theme: colours and small helper methods used by all the screens.
public class Theme {
    public static final Color NAV = new Color(33, 25, 54);
    public static final Color BG = new Color(245, 243, 250);
    public static final Color INK = new Color(33, 25, 54);
    public static final Color ACCENT = new Color(124, 58, 237);
    public static final Color DANGER = new Color(220, 38, 38);

    public static JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        if (bold) {
            l.setFont(new Font("SansSerif", Font.BOLD, size));
        } else {
            l.setFont(new Font("SansSerif", Font.PLAIN, size));
        }
        l.setForeground(INK);
        return l;
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // A white button with a purple outline (used for the less important choice in a dialog)
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBackground(Color.WHITE);
        b.setForeground(ACCENT);
        b.setOpaque(true);
        Border line = BorderFactory.createLineBorder(ACCENT, 1, true);
        b.setBorder(BorderFactory.createCompoundBorder(line, new EmptyBorder(9, 15, 9, 15)));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static Border cardBorder(int top, int left, int bottom, int right) {
        Border line = BorderFactory.createLineBorder(new Color(225, 218, 239), 1, true);
        Border space = new EmptyBorder(top, left, bottom, right);
        return BorderFactory.createCompoundBorder(line, space);
    }

    public static JScrollPane scroll(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(cardBorder(0, 0, 0, 0));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BG);
        return p;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(237, 233, 254));
        table.setSelectionForeground(INK);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setDefaultEditor(Object.class, null);   // cells cannot be edited
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setBackground(NAV);
        table.getTableHeader().setForeground(Color.WHITE);
    }
}
