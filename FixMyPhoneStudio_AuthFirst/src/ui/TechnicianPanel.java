package ui;

import repair.RepairShop;
import staff.ScreenTechnician;
import staff.SoftwareTechnician;
import staff.Technician;
import staff.TechnicianManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// The Technicians page (admin only): add, update and delete technicians.
public class TechnicianPanel extends JPanel implements ActionListener {
    private Dashboard dashboard;
    private RepairShop shop;
    private TechnicianManager manager;
    private DefaultTableModel model;
    private JTable table;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    public TechnicianPanel(Dashboard dashboard, RepairShop shop) {
        super(new BorderLayout(0, 18));
        this.dashboard = dashboard;
        this.shop = shop;
        manager = new TechnicianManager(shop);
        setBackground(Theme.BG);
        add(dashboard.heading("Technician directory", "Manage your repair specialists and track completed work."), BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Name", "Specialty", "Experience (years)", "Labour (PKR)", "Completed jobs"}, 0);
        table = new JTable(model);
        Theme.styleTable(table);
        add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        addButton = Theme.button("+ Add technician");
        updateButton = Theme.button("Update Technician");
        deleteButton = Theme.button("Delete Technician");
        updateButton.setBackground(new Color(37, 99, 235));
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
        for (Technician t : shop.getTechnicians()) {
            Object[] row = {t.getName(), manager.specialty(t), t.getExperienceYears(), t.getLabourCharge(), t.getJobsDone()};
            model.addRow(row);
        }
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addButton) {
                addTechnician();
            } else if (e.getSource() == updateButton) {
                updateTechnician();
            } else if (e.getSource() == deleteButton) {
                deleteTechnician();
            }
        } catch (NumberFormatException ex) {
            dashboard.showError(new Exception("Please enter a valid number."));
        } catch (Exception ex) {
            dashboard.showError(ex);
        }
    }

    private Technician selectedTechnician() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a technician first.");
        }
        return shop.getTechnicians().get(row);
    }

    private void addTechnician() {
        JTextField nameField = new JTextField();
        JTextField yearsField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Hardware Specialist", "Software Specialist"});
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Experience years"));
        form.add(yearsField);
        form.add(new JLabel("Specialty"));
        form.add(roleBox);
        int answer = ModernDialog.confirm(dashboard, form, "Add technician", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        int years = Integer.parseInt(yearsField.getText().trim());
        String name = nameField.getText().trim();
        if (years < 0 || years > 70 || name.isBlank()) {
            throw new IllegalArgumentException("Enter valid name and experience.");
        }
        if (roleBox.getSelectedIndex() == 0) {
            shop.addTechnician(new ScreenTechnician(name, years));
        } else {
            shop.addTechnician(new SoftwareTechnician(name, years));
        }
        dashboard.save();
        refreshTable();
    }

    private void updateTechnician() {
        Technician t = selectedTechnician();
        JTextField nameField = new JTextField(t.getName());
        JTextField labourField = new JTextField(String.valueOf(t.getLabourCharge()));
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 12));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Labour charge (PKR)"));
        form.add(labourField);
        int answer = ModernDialog.confirm(dashboard, form, "Update Technician", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            double labour = Double.parseDouble(labourField.getText().trim());
            manager.update(t, nameField.getText(), labour);
            dashboard.save();
            refreshTable();
        }
    }

    private void deleteTechnician() {
        Technician t = selectedTechnician();
        int answer = ModernDialog.confirm(dashboard, "Remove " + t.getName() + "?", "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            manager.delete(t);
            dashboard.save();
            refreshTable();
        }
    }
}
