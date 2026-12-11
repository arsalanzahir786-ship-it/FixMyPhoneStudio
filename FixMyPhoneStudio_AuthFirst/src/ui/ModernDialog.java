package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// A modern replacement for JOptionPane: coloured title bar, white card, flat buttons.
// The methods return the same numbers as JOptionPane (OK_OPTION, YES_OPTION ...),
// so the old code that checks the answer keeps working.
// The LAST button is the main button (it is purple and answers the Enter key).
public class ModernDialog implements ActionListener {
    private JDialog dialog;
    private JButton[] buttons;
    private int[] codes;
    private int result;

    private ModernDialog(Component parent, Object content, String title, int type,
                         String[] labels, int[] codes, int closeCode) {
        this.codes = codes;
        this.result = closeCode;

        Window owner = null;
        if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);

        Color headerColor = Theme.ACCENT;
        if (type == JOptionPane.ERROR_MESSAGE) {
            headerColor = Theme.DANGER;
        } else if (type == JOptionPane.WARNING_MESSAGE) {
            headerColor = new Color(217, 119, 6);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerColor);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel, BorderLayout.WEST);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(20, 24, 10, 24));
        body.add(makeContent(content), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 14, 16, 14));
        buttons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            if (i == labels.length - 1) {
                buttons[i] = Theme.button(labels[i]);
            } else {
                buttons[i] = Theme.secondaryButton(labels[i]);
            }
            buttons[i].addActionListener(this);
            footer.add(buttons[i]);
        }
        dialog.getRootPane().setDefaultButton(buttons[buttons.length - 1]);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(205, 198, 225), 1));

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(body, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        Dimension size = dialog.getSize();
        if (size.width < 420) {
            dialog.setSize(420, size.height);
        }
        dialog.setLocationRelativeTo(parent);
    }

    // Called when a button is clicked
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < buttons.length; i++) {
            if (e.getSource() == buttons[i]) {
                result = codes[i];
            }
        }
        dialog.dispose();
    }

    private int show() {
        dialog.setVisible(true);   // waits here until a button is clicked
        return result;
    }

    // ---------- Content ----------
    // A String becomes a wrapped text area. A component (form, receipt ...) is only styled.
    private Component makeContent(Object content) {
        if (content instanceof Component) {
            Component component = (Component) content;
            styleTree(component);
            return component;
        }
        String text = String.valueOf(content);
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new Font("SansSerif", Font.PLAIN, 14));
        area.setForeground(Theme.INK);
        int rows = 0;
        String[] lines = text.split("\n", -1);
        for (String line : lines) {
            rows = rows + Math.max(1, (line.length() + 35) / 36);
        }
        area.setColumns(34);
        area.setRows(rows);
        return area;
    }

    // Gives forms a clean look: white background and one simple font
    private void styleTree(Component c) {
        if (c instanceof JPanel) {
            c.setBackground(Color.WHITE);
        } else if (c instanceof JLabel) {
            if (c.getFont().getFamily().equals("Dialog")) {   // only the default font is changed
                c.setFont(new Font("SansSerif", Font.PLAIN, 13));
                c.setForeground(Theme.INK);
            }
        } else if (c instanceof JTextField) {
            JTextField field = (JTextField) c;
            field.setFont(new Font("SansSerif", Font.PLAIN, 14));
            field.setBorder(Theme.cardBorder(6, 8, 6, 8));
        } else if (c instanceof JComboBox) {
            c.setFont(new Font("SansSerif", Font.PLAIN, 13));
            c.setBackground(Color.WHITE);
        } else if (c instanceof JCheckBox || c instanceof JRadioButton) {
            c.setFont(new Font("SansSerif", Font.PLAIN, 13));
            c.setBackground(Color.WHITE);
            c.setForeground(Theme.INK);
        } else if (c instanceof JTextArea) {
            JTextArea area = (JTextArea) c;
            area.setFont(new Font("SansSerif", Font.PLAIN, 13));
            area.setBorder(new EmptyBorder(8, 10, 8, 10));
        }
        if (c instanceof Container) {
            Component[] children = ((Container) c).getComponents();
            for (Component child : children) {
                styleTree(child);
            }
        }
    }

    // ---------- Methods used by the screens ----------

    // Same idea as JOptionPane.showConfirmDialog: OK_CANCEL_OPTION or YES_NO_OPTION
    public static int confirm(Component parent, Object content, String title, int optionType) {
        String[] labels = {"Cancel", "OK"};
        int[] codes = {JOptionPane.CANCEL_OPTION, JOptionPane.OK_OPTION};
        int closeCode = JOptionPane.CANCEL_OPTION;
        if (optionType == JOptionPane.YES_NO_OPTION) {
            labels = new String[]{"No", "Yes"};
            codes = new int[]{JOptionPane.NO_OPTION, JOptionPane.YES_OPTION};
            closeCode = JOptionPane.NO_OPTION;
        }
        ModernDialog dialog = new ModernDialog(parent, content, title,
                JOptionPane.QUESTION_MESSAGE, labels, codes, closeCode);
        return dialog.show();
    }

    // A simple Yes / No question
    public static int confirm(Component parent, Object content) {
        return confirm(parent, content, "Confirm", JOptionPane.YES_NO_OPTION);
    }

    // Shows a message with one OK button. type: JOptionPane.ERROR_MESSAGE, INFORMATION_MESSAGE ...
    public static void message(Component parent, Object content, String title, int type) {
        String[] labels = {"OK"};
        int[] codes = {JOptionPane.OK_OPTION};
        ModernDialog dialog = new ModernDialog(parent, content, title, type, labels, codes, JOptionPane.OK_OPTION);
        dialog.show();
    }

    public static void message(Component parent, Object content) {
        message(parent, content, "FixMyPhone", JOptionPane.INFORMATION_MESSAGE);
    }

    // Shows your own buttons. Returns the position of the clicked button (0, 1, 2 ...)
    public static int options(Component parent, Object content, String title, String[] labels) {
        int[] codes = new int[labels.length];
        for (int i = 0; i < codes.length; i++) {
            codes[i] = i;
        }
        ModernDialog dialog = new ModernDialog(parent, content, title,
                JOptionPane.PLAIN_MESSAGE, labels, codes, 0);
        return dialog.show();
    }

    // Asks for one line of text. Returns null if the user cancels.
    public static String input(Component parent, String prompt, String startText) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        JTextField field = new JTextField(startText, 22);
        panel.add(new JLabel(prompt), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        int answer = confirm(parent, panel, "Edit", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            return field.getText();
        }
        return null;
    }
}
