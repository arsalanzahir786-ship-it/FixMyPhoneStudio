package ui;

import repair.RepairJob;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// The receipt shown as a modern card (instead of plain text).
public class ReceiptView extends JPanel {
    private static final Color GREY = new Color(107, 99, 128);

    public ReceiptView(RepairJob job) {
        super(new BorderLayout(0, 14));
        setBackground(Color.WHITE);

        // Top: shop name on the left, job number on the right
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setBackground(Color.WHITE);
        JLabel shopName = Theme.label("FixMyPhone", 22, true);
        shopName.setForeground(Theme.ACCENT);
        JLabel subtitle = Theme.label("Repair receipt  |  Registered " + job.getRegistrationDate(), 12, false);
        subtitle.setForeground(GREY);
        names.add(shopName);
        names.add(subtitle);
        top.add(names, BorderLayout.WEST);
        top.add(Theme.label("#" + String.format("%04d", job.getJobId()), 22, true), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Middle: details, then amounts, then the total box
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(Color.WHITE);

        JPanel details = new JPanel(new GridLayout(0, 2, 10, 8));
        details.setBackground(Color.WHITE);
        details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(225, 218, 239)),
                new EmptyBorder(12, 0, 12, 0)));
        addDetail(details, "Customer", job.getDevice().getOwnerName());
        addDetail(details, "Contact", job.getContact());
        addDetail(details, "Device", job.getDevice().getName());
        addDetail(details, "Fault", job.getDevice().getFault());
        addDetail(details, "Technician", job.getTechnician().getName());
        addDetail(details, "Registered", job.getRegistrationDate().toString());
        String completed = "-";
        if (job.getCompletionDate() != null) {
            completed = job.getCompletionDate().toString();
        }
        addDetail(details, "Completed", completed);
        center.add(details);
        center.add(Box.createVerticalStrut(14));

        JPanel amounts = new JPanel(new GridLayout(0, 2, 10, 6));
        amounts.setBackground(Color.WHITE);
        addAmount(amounts, "Parts", "PKR " + String.format("%,.2f", job.getQuotedParts()));
        addAmount(amounts, "Labour", "PKR " + String.format("%,.2f", job.getQuotedLabour()));
        addAmount(amounts, "Tax", String.format("%.2f", job.getTax()) + "%");
        addAmount(amounts, "Discount", String.format("%.2f", job.getDiscount()) + "%");
        center.add(amounts);
        center.add(Box.createVerticalStrut(14));

        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(new Color(237, 233, 254));
        totalBox.setBorder(new EmptyBorder(12, 16, 12, 16));
        totalBox.add(Theme.label("Total", 15, true), BorderLayout.WEST);
        JLabel total = Theme.label("PKR " + String.format("%,.2f", job.getBill()), 20, true);
        total.setForeground(Theme.ACCENT);
        totalBox.add(total, BorderLayout.EAST);
        center.add(totalBox);
        add(center, BorderLayout.CENTER);

        // Bottom: PAID / UNPAID badge, payment method and thank-you line
        JPanel bottom = new JPanel(new GridLayout(0, 1, 0, 10));
        bottom.setBackground(Color.WHITE);
        JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.setBackground(Color.WHITE);
        JLabel badge = new JLabel();
        badge.setOpaque(true);
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBorder(new EmptyBorder(5, 12, 5, 12));
        if (job.isPaid()) {
            badge.setText("PAID");
            badge.setBackground(new Color(22, 163, 74));
        } else {
            badge.setText("UNPAID");
            badge.setBackground(new Color(217, 119, 6));
        }
        statusRow.add(badge, BorderLayout.WEST);
        JLabel method = Theme.label("Payment: " + job.getPaymentMethod(), 13, false);
        method.setForeground(GREY);
        statusRow.add(method, BorderLayout.EAST);
        bottom.add(statusRow);
        JLabel thanks = Theme.label("Thank you for choosing FixMyPhone.", 12, false);
        thanks.setForeground(GREY);
        thanks.setHorizontalAlignment(SwingConstants.CENTER);
        bottom.add(thanks);
        add(bottom, BorderLayout.SOUTH);

        Dimension size = getPreferredSize();
        setPreferredSize(new Dimension(Math.max(400, size.width), size.height));
    }

    private void addDetail(JPanel panel, String name, String value) {
        JLabel nameLabel = Theme.label(name, 13, false);
        nameLabel.setForeground(GREY);
        panel.add(nameLabel);
        panel.add(Theme.label(value, 13, true));
    }

    private void addAmount(JPanel panel, String name, String value) {
        JLabel nameLabel = Theme.label(name, 13, false);
        nameLabel.setForeground(GREY);
        JLabel valueLabel = Theme.label(value, 13, true);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(nameLabel);
        panel.add(valueLabel);
    }
}
