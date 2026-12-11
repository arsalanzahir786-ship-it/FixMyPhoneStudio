package ui;

import inventory.SparePart;
import repair.RepairShop;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// The Parts & Pricing page (admin only): add, update and delete spare parts.
public class InventoryPanel extends JPanel implements ActionListener {
    private Dashboard dashboard;
    private RepairShop shop;
    private DefaultTableModel model;
    private JTable table;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JPanel warningHolder;   // shows the low stock banner when some parts are running out

    public InventoryPanel(Dashboard dashboard, RepairShop shop) {
        super(new BorderLayout(0, 18));
        this.dashboard = dashboard;
        this.shop = shop;
        setBackground(Theme.BG);
        JPanel top = Theme.panel(new BorderLayout(0, 12));
        top.add(dashboard.heading("Parts & Pricing", "Manage model-specific prices and available stock."), BorderLayout.NORTH);
        warningHolder = Theme.panel(new BorderLayout());
        top.add(warningHolder, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        String[] columns = {"Brand", "Model", "Fault", "Quality", "Price (PKR)", "Stock", "Availability"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        Theme.styleTable(table);
        table.setDefaultRenderer(Object.class, new StockRenderer());
        add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        addButton = Theme.button("Add Part");
        updateButton = Theme.button("Update Part");
        deleteButton = Theme.button("Delete Part");
        deleteButton.setBackground(new Color(190, 45, 45));
        addButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        add(buttons, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (SparePart p : shop.getParts()) {
            String availability = "Available";
            if (p.isOutOfStock()) {
                availability = "Out of stock";
            } else if (p.isLowStock()) {
                availability = "Low stock - reorder";
            }
            Object[] row = {p.brand, p.model, p.fault, p.quality, p.price, p.stock, availability};
            model.addRow(row);
        }
        StockWarning.fill(warningHolder, shop, true);
    }

    // Colours the rows: red for out of stock, yellow for low stock, white for the rest
    private class StockRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
            if (selected) {
                return c;
            }
            SparePart p = shop.getParts().get(row);
            if (p.isOutOfStock()) {
                c.setBackground(new Color(254, 226, 226));
                c.setForeground(new Color(153, 27, 27));
            } else if (p.isLowStock()) {
                c.setBackground(StockWarning.WARN_BG);
                c.setForeground(StockWarning.WARN_TEXT);
            } else {
                c.setBackground(Color.WHITE);
                c.setForeground(Theme.INK);
            }
            return c;
        }
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addButton) {
                editPart(-1);
            } else if (e.getSource() == updateButton) {
                editPart(selectedRow());
            } else if (e.getSource() == deleteButton) {
                deletePart();
            }
        } catch (NumberFormatException ex) {
            dashboard.showError(new Exception("Please enter a valid number."));
        } catch (Exception ex) {
            dashboard.showError(ex);
        }
    }

    private int selectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a part first.");
        }
        return row;
    }

    private void deletePart() {
        int row = selectedRow();
        int answer = ModernDialog.confirm(dashboard, "Delete selected part?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            shop.removePart(row);
            dashboard.save();
            refreshTable();
        }
    }

    // index = -1 means "add a new part"; otherwise the part at that row is updated
    private void editPart(int index) {
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField faultField = new JTextField();
        JTextField qualityField = new JTextField("Aftermarket");
        JTextField priceField = new JTextField("0");
        JTextField stockField = new JTextField("0");
        if (index >= 0) {
            SparePart old = shop.getParts().get(index);
            brandField.setText(old.brand);
            modelField.setText(old.model);
            faultField.setText(old.fault);
            qualityField.setText(old.quality);
            priceField.setText(String.valueOf(old.price));
            stockField.setText(String.valueOf(old.stock));
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Brand"));
        form.add(brandField);
        form.add(new JLabel("Model"));
        form.add(modelField);
        form.add(new JLabel("Fault (match intake)"));
        form.add(faultField);
        form.add(new JLabel("Quality"));
        form.add(qualityField);
        form.add(new JLabel("Price (PKR)"));
        form.add(priceField);
        form.add(new JLabel("Stock"));
        form.add(stockField);
        int answer = ModernDialog.confirm(dashboard, form, "Part details", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        double price = Double.parseDouble(priceField.getText().trim());
        int stock = Integer.parseInt(stockField.getText().trim());
        SparePart part = new SparePart(brandField.getText(), modelField.getText(), faultField.getText(), qualityField.getText(), price, stock);
        shop.putPart(index, part);
        dashboard.save();
        refreshTable();
    }
}
