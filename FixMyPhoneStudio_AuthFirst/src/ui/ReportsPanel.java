package ui;

import finance.LedgerEntry;
import finance.PaymentMethod;
import finance.RevenueReport;
import repair.RepairJob;
import repair.RepairShop;
import repair.RepairStatus;
import storage.TextFiles;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import javax.swing.table.DefaultTableModel;

// Shows the Overview page and the Business Reports page.
public class ReportsPanel extends JPanel implements ActionListener {
    private Dashboard dashboard;
    private JButton registerButton;
    private JButton exportButton;
    private JButton exportLedgerButton;
    private JComboBox<String> periodBox;
    private DefaultTableModel breakdownModel;
    private JComboBox<String> methodFilter;
    private DefaultTableModel ledgerModel;
    private JLabel ledgerTotalLabel;
    private RepairShop shop;

    public ReportsPanel(RepairShop shop, boolean overview, boolean admin, Dashboard dashboard) {
        super(new BorderLayout(0, 18));
        this.dashboard = dashboard;
        this.shop = shop;
        setBackground(Theme.BG);

        // Count the jobs
        int total = shop.getJobs().size();
        int done = 0;
        int pending = 0;
        double revenue = 0;
        double outstanding = 0;
        for (RepairJob job : shop.getJobs()) {
            String status = job.getStatus();
            if (status.equals("Done")) {
                done++;
            }
            if (status.equals("Opened") || status.equals("Estimated")) {
                pending++;
            }
            if (status.equals("Done") && !job.isPaid()) {
                outstanding = outstanding + job.getBill();
            }
        }
        // Revenue comes from the permanent payment ledger, so deleted orders are still counted
        revenue = shop.getLedgerTotal();

        // Top part: title, banner and four small cards
        JPanel top = Theme.panel(new BorderLayout(0, 12));
        String title = "Business Reports";
        String bannerText = "Repair performance";
        if (overview) {
            title = "Overview";
            bannerText = "Welcome to FixMyPhone Studio";
        }
        top.add(Theme.label(title, 30, true), BorderLayout.NORTH);

        JPanel banner = new JPanel(new BorderLayout(15, 0));
        banner.setBackground(Theme.ACCENT);
        int pad = 22;
        if (admin && !overview) {
            pad = 12;   // smaller banner: the Reports page needs the space for the tabs
        }
        banner.setBorder(BorderFactory.createEmptyBorder(pad, 22, pad, 22));
        JLabel welcome = Theme.label(bannerText, 22, true);
        welcome.setForeground(Color.WHITE);
        banner.add(welcome, BorderLayout.CENTER);
        if (overview) {
            registerButton = Theme.button("+ Register repair");
            registerButton.setBackground(Theme.NAV);
            registerButton.addActionListener(this);
            banner.add(registerButton, BorderLayout.EAST);
        }
        top.add(banner, BorderLayout.CENTER);

        JPanel cards = Theme.panel(new GridLayout(1, 4, 12, 0));
        cards.add(makeCard("TOTAL REPAIRS", "" + total, Theme.ACCENT));
        cards.add(makeCard("PENDING", "" + pending, new Color(180, 100, 0)));
        cards.add(makeCard("COMPLETED", "" + done, new Color(5, 150, 105)));
        if (admin) {
            String money = "Rs " + String.format("%,.0f", revenue);
            cards.add(makeCard("REVENUE", money, new Color(37, 99, 235)));
        }
        top.add(cards, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Bottom part: one bar for each status
        JPanel chart = new JPanel(new GridLayout(0, 1, 0, 12));
        chart.setBackground(Color.WHITE);
        chart.setBorder(Theme.cardBorder(20, 20, 20, 20));
        chart.add(Theme.label("Repair status distribution", 20, true));
        for (RepairStatus st : RepairStatus.values()) {
            int count = 0;
            for (RepairJob job : shop.getJobs()) {
                if (job.getStatus().equals(st.getLabel())) {
                    count++;
                }
            }
            JProgressBar bar = new JProgressBar(0, Math.max(1, total));
            bar.setValue(count);
            bar.setStringPainted(true);
            bar.setString(st.getLabel() + "  |  " + count);
            bar.setForeground(Theme.ACCENT);
            chart.add(bar);
        }
        if (admin) {
            String text = "Outstanding payments: PKR " + String.format("%,.2f", outstanding);
            chart.add(Theme.label(text, 18, true));
        }
        if (admin && !overview) {
            // Reports page for the admin: status chart on the left, revenue record on the right
            JPanel both = Theme.panel(new GridLayout(1, 2, 18, 0));
            both.add(chart);
            both.add(makeRevenuePanel());
            JTabbedPane pages = new JTabbedPane();
            pages.addTab("Status and revenue", both);
            pages.addTab("Payment methods", makeMethodPanel());
            pages.addTab("Payment ledger", makeLedgerPanel());
            add(pages, BorderLayout.CENTER);
        } else {
            add(chart, BorderLayout.CENTER);
        }
    }

    // Revenue record: today / this month / this year, and tables for each day, month and year
    private JPanel makeRevenuePanel() {
        JPanel box = new JPanel(new BorderLayout(0, 12));
        box.setBackground(Color.WHITE);
        box.setBorder(Theme.cardBorder(20, 20, 20, 20));

        RevenueReport daily = new RevenueReport(shop, RevenueReport.Period.DAILY);
        RevenueReport monthly = new RevenueReport(shop, RevenueReport.Period.MONTHLY);
        RevenueReport yearly = new RevenueReport(shop, RevenueReport.Period.YEARLY);
        LocalDate today = LocalDate.now();

        JPanel head = new JPanel(new BorderLayout(0, 10));
        head.setBackground(Color.WHITE);
        head.add(Theme.label("Revenue record", 20, true), BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(Color.WHITE);
        cards.add(makeCard("TODAY", money(daily.revenueFor(daily.keyFor(today))), new Color(5, 150, 105)));
        cards.add(makeCard("THIS MONTH", money(monthly.revenueFor(monthly.keyFor(today))), new Color(37, 99, 235)));
        cards.add(makeCard("THIS YEAR", money(yearly.revenueFor(yearly.keyFor(today))), Theme.ACCENT));
        head.add(cards, BorderLayout.CENTER);
        box.add(head, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Daily", makeRevenueTable(daily));
        tabs.addTab("Monthly", makeRevenueTable(monthly));
        tabs.addTab("Yearly", makeRevenueTable(yearly));
        box.add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        exportButton = Theme.button("Export revenue to CSV");
        exportButton.addActionListener(this);
        bottom.add(exportButton);
        box.add(bottom, BorderLayout.SOUTH);
        return box;
    }

    // One table: Period | Paid jobs | Revenue, newest period first, with the total below
    private JPanel makeRevenueTable(RevenueReport report) {
        String first;
        if (report.getPeriod() == RevenueReport.Period.DAILY) {
            first = "Day";
        } else if (report.getPeriod() == RevenueReport.Period.MONTHLY) {
            first = "Month";
        } else {
            first = "Year";
        }
        DefaultTableModel model = new DefaultTableModel(new String[]{first, "Paid jobs", "Revenue (PKR)"}, 0);
        for (String key : report.periods()) {
            Object[] row = {key, report.jobsFor(key), String.format("%,.2f", report.revenueFor(key))};
            model.addRow(row);
        }
        JTable table = new JTable(model);
        Theme.styleTable(table);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.add(Theme.scroll(table), BorderLayout.CENTER);
        String total = "Total received: PKR " + String.format("%,.2f", report.total());
        if (report.periods().isEmpty()) {
            total = "No payments recorded yet.";
        }
        panel.add(Theme.label(total, 15, true), BorderLayout.SOUTH);
        return panel;
    }

    // ---------- Payment methods: cash, card and online ----------
    private JPanel makeMethodPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 18, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(Theme.cardBorder(16, 16, 16, 16));

        // Left: total money and number of payments for each method
        RevenueReport all = new RevenueReport(shop, RevenueReport.Period.YEARLY);
        DefaultTableModel totals = new DefaultTableModel(new String[]{"Method", "Payments", "Amount (PKR)", "Share"}, 0);
        for (String name : methodNames(all)) {
            double share = 0;
            if (all.total() > 0) {
                share = all.methodTotal(name) * 100 / all.total();
            }
            Object[] row = {name, all.methodCount(name), String.format("%,.2f", all.methodTotal(name)),
                    String.format("%.1f%%", share)};
            totals.addRow(row);
        }
        int count = shop.getLedger().size();
        Object[] totalRow = {"Total", count, String.format("%,.2f", all.total()), "100%"};
        totals.addRow(totalRow);
        JTable totalsTable = new JTable(totals);
        Theme.styleTable(totalsTable);
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBackground(Color.WHITE);
        left.add(Theme.label("Cash, card and online payments (all time)", 16, true), BorderLayout.NORTH);
        left.add(Theme.scroll(totalsTable), BorderLayout.CENTER);
        panel.add(left);

        // Right: the same split for every day, month or year
        periodBox = new JComboBox<>(new String[]{"Daily", "Monthly", "Yearly"});
        periodBox.setSelectedIndex(1);
        periodBox.addActionListener(this);
        breakdownModel = new DefaultTableModel();
        JTable breakdownTable = new JTable(breakdownModel);
        Theme.styleTable(breakdownTable);
        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBackground(Color.WHITE);
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rightTop.setBackground(Color.WHITE);
        rightTop.add(Theme.label("Payments by period", 16, true));
        rightTop.add(periodBox);
        right.add(rightTop, BorderLayout.NORTH);
        right.add(Theme.scroll(breakdownTable), BorderLayout.CENTER);
        panel.add(right);
        fillBreakdown();
        return panel;
    }

    // Cash, Card, Online (and "Not recorded" only if old payments have no method)
    private List<String> methodNames(RevenueReport report) {
        List<String> names = new ArrayList<>();
        for (PaymentMethod method : PaymentMethod.values()) {
            names.add(method.getShortName());
        }
        if (report.methodCount(LedgerEntry.NOT_RECORDED) > 0) {
            names.add(LedgerEntry.NOT_RECORDED);
        }
        return names;
    }

    // Fills the table on the right of the Payment methods tab: Period | Cash | Card | Online | Total
    private void fillBreakdown() {
        RevenueReport.Period period = RevenueReport.Period.MONTHLY;
        if (periodBox.getSelectedIndex() == 0) {
            period = RevenueReport.Period.DAILY;
        } else if (periodBox.getSelectedIndex() == 2) {
            period = RevenueReport.Period.YEARLY;
        }
        RevenueReport report = new RevenueReport(shop, period);
        List<String> names = methodNames(new RevenueReport(shop, RevenueReport.Period.YEARLY));
        List<String> columns = new ArrayList<>();
        columns.add("Period");
        columns.addAll(names);
        columns.add("Total");
        breakdownModel.setRowCount(0);
        breakdownModel.setColumnIdentifiers(columns.toArray());
        for (String key : report.periods()) {
            List<Object> row = new ArrayList<>();
            row.add(key);
            for (String name : names) {
                row.add(String.format("%,.0f", report.revenueFor(key, name)));
            }
            row.add(String.format("%,.0f", report.revenueFor(key)));
            breakdownModel.addRow(row.toArray());
        }
    }

    // ---------- Payment ledger: every payment ever received ----------
    private JPanel makeLedgerPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(Theme.cardBorder(16, 16, 16, 16));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tools.setBackground(Color.WHITE);
        tools.add(Theme.label("Every payment received (kept even if the order is deleted)", 16, true));
        methodFilter = new JComboBox<>(new String[]{"All methods", "Cash", "Card", "Online"});
        methodFilter.addActionListener(this);
        tools.add(methodFilter);
        exportLedgerButton = Theme.button("Export ledger to CSV");
        exportLedgerButton.addActionListener(this);
        tools.add(exportLedgerButton);
        panel.add(tools, BorderLayout.NORTH);

        String[] columns = {"Entry", "Date", "Order", "Customer", "Device", "Method", "Amount (PKR)", "Order status"};
        ledgerModel = new DefaultTableModel(columns, 0);
        JTable ledgerTable = new JTable(ledgerModel);
        Theme.styleTable(ledgerTable);
        panel.add(Theme.scroll(ledgerTable), BorderLayout.CENTER);

        ledgerTotalLabel = Theme.label("", 15, true);
        panel.add(ledgerTotalLabel, BorderLayout.SOUTH);
        fillLedger();
        return panel;
    }

    // Fills the ledger table (newest payment first) for the chosen method
    private void fillLedger() {
        Set<Integer> activeOrders = new HashSet<>();
        for (RepairJob job : shop.getJobs()) {
            activeOrders.add(job.getJobId());
        }
        String wanted = (String) methodFilter.getSelectedItem();
        ledgerModel.setRowCount(0);
        double sum = 0;
        int shown = 0;
        List<LedgerEntry> entries = shop.getLedger();
        for (int i = entries.size() - 1; i >= 0; i--) {
            LedgerEntry entry = entries.get(i);
            if (methodFilter.getSelectedIndex() != 0 && !entry.getMethodName().equals(wanted)) {
                continue;
            }
            String orderStatus = "Deleted";
            if (activeOrders.contains(entry.getJobId())) {
                orderStatus = "Active";
            }
            Object[] row = {entry.getEntryId(), entry.getDate().toString(),
                    "#" + String.format("%04d", entry.getJobId()), entry.getCustomer(), entry.getDevice(),
                    entry.getMethodName(), String.format("%,.2f", entry.getAmount()), orderStatus};
            ledgerModel.addRow(row);
            sum = sum + entry.getAmount();
            shown++;
        }
        ledgerTotalLabel.setText(shown + " payment(s) shown  |  Total: PKR " + String.format("%,.2f", sum));
    }

    private void exportLedger() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("payment-ledger.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            TextFiles.exportLedger(shop, chooser.getSelectedFile());
            ModernDialog.message(this, "Payment ledger saved to " + chooser.getSelectedFile().getName());
        } catch (IOException ex) {
            dashboard.showError(new Exception("Could not write the file: " + ex.getMessage()));
        }
    }

    private String money(double amount) {
        return "Rs " + String.format("%,.0f", amount);
    }

    private void exportRevenue() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("revenue.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            TextFiles.exportRevenue(shop, chooser.getSelectedFile());
            ModernDialog.message(this, "Revenue record saved to " + chooser.getSelectedFile().getName());
        } catch (IOException ex) {
            dashboard.showError(new Exception("Could not write the file: " + ex.getMessage()));
        }
    }

    private JPanel makeCard(String title, String value, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(Theme.cardBorder(16, 14, 16, 14));
        p.add(Theme.label(title, 12, true));
        JLabel amount = Theme.label(value, 23, true);
        amount.setForeground(color);
        p.add(amount);
        return p;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == exportButton) {
            exportRevenue();
        } else if (e.getSource() == exportLedgerButton) {
            exportLedger();
        } else if (e.getSource() == periodBox) {
            fillBreakdown();
        } else if (e.getSource() == methodFilter) {
            fillLedger();
        } else if (e.getSource() == registerButton) {
            try {
                dashboard.newRepair();
            } catch (NumberFormatException ex) {
                dashboard.showError(new Exception("Please enter a valid number."));
            } catch (Exception ex) {
                dashboard.showError(ex);
            }
        }
    }
}
