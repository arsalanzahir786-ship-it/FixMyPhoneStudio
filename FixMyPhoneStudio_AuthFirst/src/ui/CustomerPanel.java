package ui;

import customers.Customer;
import customers.CustomerManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// The Customers page: a table plus two buttons.
public class CustomerPanel extends JPanel implements ActionListener {
    private Dashboard dashboard;
    private CustomerManager manager;
    private DefaultTableModel model;
    private JTable table;
    private JButton registerButton;
    private JButton updateButton;
    private JButton deleteButton;

    public CustomerPanel(Dashboard dashboard, CustomerManager manager) {
        super(new BorderLayout(0, 18));
        this.dashboard = dashboard;
        this.manager = manager;
        setBackground(Theme.BG);
        add(dashboard.heading("Customers", "Customer directory and repair history"), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Name", "Contact", "Repairs", "Website account"}, 0);
        table = new JTable(model);
        Theme.styleTable(table);
        add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        registerButton = Theme.button("Register customer");
        updateButton = Theme.button("Update name");
        deleteButton = Theme.button("Delete customer");
        deleteButton.setBackground(Theme.DANGER);
        registerButton.addActionListener(this);
        updateButton.addActionListener(this);
        deleteButton.addActionListener(this);
        buttons.add(registerButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        add(buttons, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Customer c : manager.all()) {
            String account = "-";
            if (c.hasWebAccount()) {
                account = c.getEmail();
            }
            Object[] row = {c.getName(), c.getContact(), manager.repairCount(c), account};
            model.addRow(row);
        }
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == registerButton) {
                registerCustomer();
            } else if (e.getSource() == updateButton) {
                updateName();
            } else if (e.getSource() == deleteButton) {
                deleteCustomer();
            }
        } catch (Exception ex) {
            dashboard.showError(ex);
        }
    }

    private void registerCustomer() {
        JTextField nameField = new JTextField(20);
        JTextField contactField = new JTextField(20);
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Contact"));
        form.add(contactField);
        int answer = ModernDialog.confirm(this, form, "New customer", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            manager.register(nameField.getText(), contactField.getText());
            dashboard.save();
            refreshTable();
        }
    }

    private void updateName() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a customer.");
        }
        Customer customer = manager.all().get(row);
        String newName = ModernDialog.input(this, "Customer name", customer.getName());
        if (newName != null) {
            customer.setName(newName);
            dashboard.save();
            refreshTable();
        }
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a customer.");
        }
        Customer customer = manager.all().get(row);
        int answer = ModernDialog.confirm(this, "Delete customer " + customer.getName() + "?",
                "Delete customer", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            manager.delete(customer);
            dashboard.save();
            refreshTable();
        }
    }
}
