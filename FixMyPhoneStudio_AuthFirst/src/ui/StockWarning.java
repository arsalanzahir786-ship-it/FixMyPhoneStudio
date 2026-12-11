package ui;

import inventory.SparePart;
import repair.RepairShop;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

// Low stock warning: a yellow banner for the pages, and the text used in pop-up messages.
// A part is "about to run out" when its stock is SparePart.LOW_STOCK_LIMIT (2) or less.
public class StockWarning {
    public static final Color WARN_BG = new Color(254, 243, 199);
    public static final Color WARN_LINE = new Color(245, 158, 11);
    public static final Color WARN_TEXT = new Color(120, 53, 15);

    // Fills the holder panel with the warning banner (or leaves it empty when all stock is fine)
    public static void fill(JPanel holder, RepairShop shop, boolean admin) {
        holder.removeAll();
        List<SparePart> low = shop.getLowStockParts();
        if (!low.isEmpty()) {
            holder.add(banner(low, admin), BorderLayout.CENTER);
        }
        holder.revalidate();
        holder.repaint();
    }

    private static JPanel banner(List<SparePart> low, boolean admin) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(WARN_BG);
        Border line = BorderFactory.createMatteBorder(0, 5, 0, 0, WARN_LINE);
        p.setBorder(BorderFactory.createCompoundBorder(line, new EmptyBorder(10, 14, 10, 14)));

        JLabel title = new JLabel("\u26A0  Low stock warning: " + low.size() + " part(s) are running out");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(WARN_TEXT);
        p.add(title, BorderLayout.NORTH);

        String advice = "Ask the admin to restock these parts.";
        if (admin) {
            advice = "Restock them from Parts & Pricing (select the part, then Update Part).";
        }
        // The part names are typed by the admin, so < and & are escaped before using HTML
        String lines = partList(low, "\n").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        lines = lines.replace("\n", "<br>");
        JLabel details = new JLabel("<html>" + lines + "<br><i>" + advice + "</i></html>");
        details.setFont(new Font("SansSerif", Font.PLAIN, 12));
        details.setForeground(WARN_TEXT);
        p.add(details, BorderLayout.CENTER);
        return p;
    }

    // One line per part, for example "Apple iPhone 11 - Screen (Original): only 1 left"
    public static String partList(List<SparePart> parts, String separator) {
        String text = "";
        for (int i = 0; i < parts.size(); i++) {
            SparePart p = parts.get(i);
            if (i > 0) {
                text = text + separator;
            }
            text = text + "\u2022 " + p.describe() + ": " + stockText(p);
        }
        return text;
    }

    public static String stockText(SparePart p) {
        if (p.isOutOfStock()) {
            return "OUT OF STOCK";
        }
        return "only " + p.stock + " left";
    }

    // Pop-up shown after a part is used for a repair and its stock is now low
    public static void afterPartUsed(Component parent, SparePart used, int remaining) {
        String status = "only " + remaining + " left in stock.";
        if (remaining <= 0) {
            status = "now OUT OF STOCK.";
        }
        String message = used.describe() + " is " + status
                + "\n\nPlease restock this part before it runs out.";
        ModernDialog.message(parent, message, "Low stock warning", JOptionPane.WARNING_MESSAGE);
    }

    // Pop-up shown once when someone signs in and some parts are running out
    public static void showAtSignIn(Component parent, RepairShop shop, boolean admin) {
        List<SparePart> low = shop.getLowStockParts();
        if (low.isEmpty()) {
            return;
        }
        String advice = "Ask the admin to restock them.";
        if (admin) {
            advice = "Restock them from Parts & Pricing.";
        }
        String message = low.size() + " part(s) are about to run out:\n\n"
                + partList(low, "\n") + "\n\n" + advice;
        ModernDialog.message(parent, message, "Low stock warning", JOptionPane.WARNING_MESSAGE);
    }
}
