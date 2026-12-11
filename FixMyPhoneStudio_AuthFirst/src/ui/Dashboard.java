package ui;

import app.FixMyPhoneMain;
import customers.Customer;
import customers.CustomerManager;
import devices.Device;
import devices.Phone;
import devices.SmartPhone;
import devices.Tablet;
import finance.Invoice;
import finance.Payment;
import finance.PaymentMethod;
import inventory.InventoryManager;
import inventory.SparePart;
import notifications.Notifier;
import repair.RepairJob;
import repair.RepairShop;
import repair.RepairStatus;
import staff.Technician;
import staff.TechnicianManager;
import storage.DataStore;
import storage.ImportResult;
import storage.PhotoStore;
import storage.TextFiles;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// The main window. Every button and menu item is an "event source".
// This class is the "listener": actionPerformed() runs when any of them is clicked.
// It is also a ListSelectionListener: valueChanged() runs when a row of the jobs table is selected.
public class Dashboard extends JFrame implements ActionListener, ListSelectionListener {
    private RepairShop shop;
    private boolean admin;
    private String username;
    private TechnicianManager technicianManager;
    private InventoryManager inventoryManager;
    private CustomerManager customerManager;

    // Buttons of the side menu
    private JButton navOverview, navJobs, navNew, navCustomers;
    private JButton navTechnicians, navParts, navReports, navEmployees, navSignOut;
    private JButton activeNav;
    private Color navColor = new Color(55, 43, 78);

    // Menu bar items
    private JMenuItem miExport, miImport, miSignOut, miExit, miAbout;
    private JMenuItem miOverview, miJobs, miNew, miCustomers;
    private JMenuItem miTechnicians, miParts, miReports, miEmployees;

    // Repair jobs page
    private JPanel body;
    private JPanel metricsPanel;
    private JTextField searchField;
    private JComboBox<String> filterBox;
    private JButton btnSearch, btnNewRepair, btnEstimate, btnComplete;
    private JButton btnPayment, btnReceipt, btnPhoto, btnCompletionDate, btnCancel, btnDelete;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<RepairJob> visibleJobs = new ArrayList<>();
    private JLabel jobDetails;          // "who repaired it and what was the fault" for the selected job
    private JPanel stockWarningHolder;  // low stock banner on the repair jobs page

    // Employees page
    private JTable employeeTable;
    private JButton btnAddEmployee, btnRemoveEmployee;

    public Dashboard(RepairShop shop, String username) {
        super("FixMyPhone Studio | Repair management");
        this.shop = shop;
        this.username = username;
        this.admin = username.equalsIgnoreCase("admin");
        technicianManager = new TechnicianManager(shop);
        inventoryManager = new InventoryManager(shop);
        customerManager = new CustomerManager(shop);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);

        buildSideMenu();
        buildMenuBar();

        body = Theme.panel(new BorderLayout(0, 18));
        body.setBorder(new EmptyBorder(26, 26, 26, 26));
        add(body, BorderLayout.CENTER);

        // Parts of the repair jobs page that are created only once
        searchField = new JTextField(22);
        searchField.setBorder(Theme.cardBorder(7, 9, 7, 9));
        searchField.addActionListener(this);
        String[] statuses = {"All statuses", "Opened", "Estimated", "Done", "Cancelled"};
        filterBox = new JComboBox<>(statuses);
        filterBox.addActionListener(this);
        String[] columns = {"Job ID", "Customer", "Device", "Fault", "Technician", "Status", "Registered", "Completed", "Bill (PKR)", "Payment", "Priority", "Photo"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(this);   // updates the job details line

        jobDetails = Theme.label("", 13, false);
        stockWarningHolder = Theme.panel(new BorderLayout());

        openPage(navOverview);
    }

    // ---------------------------------------------------------------
    // Building the window
    // ---------------------------------------------------------------
    private void buildSideMenu() {
        JPanel nav = new JPanel();
        nav.setBackground(Theme.NAV);
        nav.setPreferredSize(new Dimension(210, 0));
        nav.setBorder(new EmptyBorder(28, 18, 20, 18));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));

        JLabel brand = Theme.label("FixMyPhone", 24, true);
        brand.setForeground(Color.WHITE);
        nav.add(brand);
        JLabel sub = Theme.label("SERVICE DESK", 11, true);
        sub.setForeground(new Color(196, 181, 253));
        nav.add(sub);
        nav.add(Box.createVerticalStrut(40));

        navOverview = addNavButton(nav, "Overview");
        navJobs = addNavButton(nav, "Repair Jobs");
        navNew = addNavButton(nav, "New repair");
        navCustomers = addNavButton(nav, "Customers");
        if (admin) {
            navTechnicians = addNavButton(nav, "Technicians");
            navParts = addNavButton(nav, "Parts & Pricing");
            navReports = addNavButton(nav, "Reports");
            navEmployees = addNavButton(nav, "Employees");
        }

        nav.add(Box.createVerticalGlue());
        navSignOut = Theme.button("Sign out");
        navSignOut.addActionListener(this);
        nav.add(navSignOut);

        String role = "Employee: ";
        if (admin) {
            role = "Admin: ";
        }
        JLabel who = Theme.label(role + username, 12, false);
        who.setForeground(Color.WHITE);
        nav.add(who);

        add(nav, BorderLayout.WEST);
    }

    private JButton addNavButton(JPanel nav, String text) {
        JButton b = Theme.button(text);
        b.setBackground(navColor);
        b.setMaximumSize(new Dimension(180, 44));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(this);   // this class listens to the button
        nav.add(b);
        nav.add(Box.createVerticalStrut(10));
        return b;
    }

    private void buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        miExport = addMenuItem(fileMenu, "Export repairs to CSV file");
        miImport = addMenuItem(fileMenu, "Import customers from text file");
        fileMenu.addSeparator();
        miSignOut = addMenuItem(fileMenu, "Sign out");
        miExit = addMenuItem(fileMenu, "Exit");
        bar.add(fileMenu);

        JMenu goMenu = new JMenu("Go to");
        miOverview = addMenuItem(goMenu, "Overview");
        miJobs = addMenuItem(goMenu, "Repair Jobs");
        miNew = addMenuItem(goMenu, "New repair");
        miCustomers = addMenuItem(goMenu, "Customers");
        if (admin) {
            goMenu.addSeparator();
            miTechnicians = addMenuItem(goMenu, "Technicians");
            miParts = addMenuItem(goMenu, "Parts & Pricing");
            miReports = addMenuItem(goMenu, "Reports");
            miEmployees = addMenuItem(goMenu, "Employees");
        }
        bar.add(goMenu);

        JMenu helpMenu = new JMenu("Help");
        miAbout = addMenuItem(helpMenu, "About");
        bar.add(helpMenu);

        setJMenuBar(bar);
    }

    private JMenuItem addMenuItem(JMenu menu, String text) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(this);
        menu.add(item);
        return item;
    }

    // Makes the chosen side-menu button purple and the others dark
    private void setActive(JButton button) {
        if (activeNav != null) {
            activeNav.setBackground(navColor);
        }
        activeNav = button;
        activeNav.setBackground(Theme.ACCENT);
    }

    // ---------------------------------------------------------------
    // Event handling (delegation event model)
    // ---------------------------------------------------------------
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();   // which button / menu item was used?
        try {
            if (source == navOverview || source == miOverview) {
                openPage(navOverview);
            } else if (source == navJobs || source == miJobs) {
                openPage(navJobs);
            } else if (source == navNew || source == miNew || source == btnNewRepair) {
                newRepair();
            } else if (source == navCustomers || source == miCustomers) {
                openPage(navCustomers);
            } else if (source == navTechnicians || source == miTechnicians) {
                openPage(navTechnicians);
            } else if (source == navParts || source == miParts) {
                openPage(navParts);
            } else if (source == navReports || source == miReports) {
                openPage(navReports);
            } else if (source == navEmployees || source == miEmployees) {
                openPage(navEmployees);
            } else if (source == navSignOut || source == miSignOut) {
                dispose();
                FixMyPhoneMain.showLogin(shop);
            } else if (source == miExit) {
                System.exit(0);
            } else if (source == miExport) {
                exportRepairs();
            } else if (source == miImport) {
                importCustomers();
            } else if (source == miAbout) {
                showAbout();
            } else if (source == btnSearch || source == searchField || source == filterBox) {
                refresh();
            } else if (source == btnEstimate) {
                estimate();
            } else if (source == btnComplete) {
                completeJob();
            } else if (source == btnCompletionDate) {
                changeCompletionDate();
            } else if (source == btnPayment) {
                payment();
            } else if (source == btnReceipt) {
                showReceipt(selectedJob());
            } else if (source == btnPhoto) {
                viewPhoto(selectedJob());
            } else if (source == btnCancel) {
                cancelJob();
            } else if (source == btnDelete) {
                deleteOrder();
            } else if (source == btnAddEmployee) {
                addEmployee();
            } else if (source == btnRemoveEmployee) {
                removeEmployee();
            }
        } catch (NumberFormatException ex) {
            showError(new Exception("Please enter a valid number."));
        } catch (IllegalArgumentException ex) {
            showError(ex);
        } catch (IllegalStateException ex) {
            showError(ex);
        } catch (Exception ex) {
            showError(new Exception("Something went wrong: " + ex.getMessage()));
        }
    }

    void showError(Exception e) {
        ModernDialog.message(this, e.getMessage(), "FixMyPhone", JOptionPane.ERROR_MESSAGE);
    }

    // Saves the shop to the data file and refreshes the jobs table
    void save() {
        try {
            DataStore.save(shop);
        } catch (Exception e) {
            showError(new Exception("Changes are in memory only: " + e.getMessage()));
        }
        refresh();
    }

    JPanel heading(String title, String subtitle) {
        JPanel p = Theme.panel(new GridLayout(2, 1, 0, 4));
        p.add(Theme.label(title, 30, true));
        p.add(Theme.label(subtitle, 13, false));
        return p;
    }

    // ---------------------------------------------------------------
    // Pages
    // ---------------------------------------------------------------
    private void openPage(JButton navButton) {
        if (navButton == navOverview) {
            display(new ReportsPanel(shop, true, admin, this));
        } else if (navButton == navJobs) {
            showJobsPage();
        } else if (navButton == navCustomers) {
            display(new CustomerPanel(this, customerManager));
        } else if (navButton == navTechnicians) {
            display(new TechnicianPanel(this, shop));
        } else if (navButton == navParts) {
            display(new InventoryPanel(this, shop));
        } else if (navButton == navReports) {
            display(new ReportsPanel(shop, false, admin, this));
        } else if (navButton == navEmployees) {
            showEmployees();
        }
        setActive(navButton);
    }

    private void display(JPanel panel) {
        body.removeAll();
        body.add(panel, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
    }

    private void showJobsPage() {
        body.removeAll();

        JPanel top = Theme.panel(new BorderLayout(0, 18));
        top.add(heading("Repair workspace", "Manage intake, diagnostics, billing and service delivery."), BorderLayout.NORTH);
        metricsPanel = Theme.panel(new GridLayout(1, 4, 12, 0));
        top.add(metricsPanel, BorderLayout.CENTER);
        top.add(stockWarningHolder, BorderLayout.SOUTH);
        body.add(top, BorderLayout.NORTH);

        JPanel center = Theme.panel(new BorderLayout(0, 12));

        JPanel tools = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnSearch = makeButton("Search");
        btnNewRepair = makeButton("+ New repair");
        tools.add(Theme.label("Search", 13, true));
        tools.add(searchField);
        tools.add(btnSearch);
        tools.add(filterBox);
        tools.add(btnNewRepair);
        center.add(tools, BorderLayout.NORTH);

        center.add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel actions = Theme.panel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnEstimate = makeButton("Estimate");
        btnComplete = makeButton("Complete");
        btnPayment = makeButton("Payment");
        btnReceipt = makeButton("Receipt");
        btnPhoto = makeButton("Photo");
        btnCompletionDate = makeButton("Completion date");
        actions.add(btnEstimate);
        actions.add(btnComplete);
        actions.add(btnPayment);
        actions.add(btnReceipt);
        actions.add(btnPhoto);
        actions.add(btnCompletionDate);
        if (admin) {
            btnCancel = makeButton("Cancel");
            btnDelete = makeButton("Delete order");
            btnDelete.setBackground(new Color(185, 28, 28));
            actions.add(btnCancel);
            actions.add(btnDelete);
        }
        // Details of the selected job (fault + technician), shown above the action buttons
        JPanel detailsCard = new JPanel(new BorderLayout());
        detailsCard.setBackground(Color.WHITE);
        detailsCard.setBorder(Theme.cardBorder(10, 14, 10, 14));
        detailsCard.add(jobDetails, BorderLayout.CENTER);
        JPanel bottom = Theme.panel(new BorderLayout(0, 8));
        bottom.add(detailsCard, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.SOUTH);
        center.add(bottom, BorderLayout.SOUTH);
        body.add(center, BorderLayout.CENTER);

        refresh();
        body.revalidate();
        body.repaint();
    }

    private JButton makeButton(String text) {
        JButton b = Theme.button(text);
        b.addActionListener(this);
        return b;
    }

    // Fills the table with the jobs that match the search text and the status filter
    private void refresh() {
        tableModel.setRowCount(0);
        visibleJobs.clear();
        String searchText = searchField.getText().trim().toLowerCase();
        String chosenStatus = (String) filterBox.getSelectedItem();

        for (RepairJob job : shop.getJobs()) {
            String text = job.getJobId() + " " + job.getDevice().getOwnerName() + " "
                    + job.getDevice().getName() + " " + job.getContact() + " "
                    + job.getDevice().getFault() + " " + job.getTechnician().getName();
            boolean textMatches = text.toLowerCase().contains(searchText);
            boolean statusMatches = filterBox.getSelectedIndex() == 0 || job.getStatus().equals(chosenStatus);
            if (textMatches && statusMatches) {
                visibleJobs.add(job);
                tableModel.addRow(makeRow(job));
            }
        }
        updateMetrics();
        StockWarning.fill(stockWarningHolder, shop, admin);
        showJobDetails();
    }

    // Called when the selected row of the jobs table changes
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            showJobDetails();
        }
    }

    // Shows the fault and the technician who repaired (or is repairing) the selected job
    private void showJobDetails() {
        if (jobDetails == null) {
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0 || row >= visibleJobs.size()) {
            jobDetails.setText("Select a repair job to see its fault and the technician who repaired it.");
            return;
        }
        RepairJob job = visibleJobs.get(row);
        Technician tech = job.getTechnician();
        String techText = tech.getName() + " (" + technicianManager.specialty(tech) + ")";

        String work;
        RepairStatus status = job.getStatusEnum();
        if (status == RepairStatus.DONE) {
            work = "Repaired by: " + techText;
            if (job.getCompletionDate() != null) {
                work = work + " on " + job.getCompletionDate();
            }
        } else if (status == RepairStatus.CANCELLED) {
            work = "Was assigned to: " + techText + " (job cancelled, not repaired)";
        } else {
            work = "Assigned to: " + techText + " (repair not finished yet)";
        }

        String text = "<html><b>Order #" + String.format("%04d", job.getJobId()) + "</b>"
                + " &nbsp;|&nbsp; " + escape(job.getDevice().getName())
                + " &nbsp;|&nbsp; <b>Fault:</b> " + escape(job.getDevice().getFault())
                + " &nbsp;|&nbsp; <b>" + escape(work) + "</b></html>";
        jobDetails.setText(text);
    }

    // Names and faults are typed by people, so < and & are escaped before using them in HTML
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // Called by the login window after the dashboard is visible
    public void showStockWarningAtSignIn() {
        StockWarning.showAtSignIn(this, shop, admin);
    }

    private Object[] makeRow(RepairJob job) {
        String paid = "Unpaid";
        if (job.isPaid()) {
            paid = "Paid";
        }
        String priority = "Normal";
        if (job.isUrgent()) {
            priority = "Urgent";
        }
        String completedText = "-";
        if (job.getCompletionDate() != null) {
            completedText = job.getCompletionDate().toString();
        }
        String photoText = "-";
        if (PhotoStore.exists(job.getJobId())) {
            photoText = "Yes";
        }
        Object[] row = {
            "#" + String.format("%04d", job.getJobId()),
            job.getDevice().getOwnerName(),
            job.getDevice().getName(),
            job.getDevice().getFault(),
            job.getTechnician().getName(),
            job.getStatus(),
            job.getRegistrationDate().toString(),
            completedText,
            String.format("%,.2f", job.getBill()),
            paid,
            priority,
            photoText
        };
        return row;
    }

    private void updateMetrics() {
        if (metricsPanel == null) {
            return;
        }
        int inProgress = 0;
        int completed = 0;
        double collected = shop.getLedgerTotal();   // all payments ever received (deleted orders included)
        for (RepairJob job : shop.getJobs()) {
            if (job.getStatus().equals("Opened") || job.getStatus().equals("Estimated")) {
                inProgress++;
            }
            if (job.getStatus().equals("Done")) {
                completed++;
            }
        }
        metricsPanel.removeAll();
        addMetric("TOTAL JOBS", "" + shop.getJobs().size());
        addMetric("IN PROGRESS", "" + inProgress);
        addMetric("COMPLETED", "" + completed);
        if (admin) {
            addMetric("COLLECTED", "Rs " + String.format("%,.0f", collected));
        }
        metricsPanel.revalidate();
        metricsPanel.repaint();
    }

    private void addMetric(String title, String value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(Theme.cardBorder(18, 16, 18, 16));
        p.add(Theme.label(title, 12, true));
        p.add(Theme.label(value, 23, true));
        metricsPanel.add(p);
    }

    private RepairJob selectedJob() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a repair job first.");
        }
        return visibleJobs.get(row);
    }

    // ---------------------------------------------------------------
    // Repair actions
    // ---------------------------------------------------------------
    // Opens the "New repair intake" form and adds a job
    void newRepair() {
        if (shop.getTechnicians().isEmpty()) {
            throw new IllegalStateException("Add a technician first.");
        }
        JTextField ownerField = new JTextField();
        JTextField contactField = new JTextField();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Phone", "SmartPhone", "Tablet"});
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField storageField = new JTextField("128");
        JTextField faultField = new JTextField();
        JComboBox<String> techBox = new JComboBox<>();
        for (Technician t : shop.getTechnicians()) {
            techBox.addItem(t.getName() + " / " + technicianManager.specialty(t));
        }
        JCheckBox urgentBox = new JCheckBox("Urgent repair");

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Customer"));
        form.add(ownerField);
        form.add(new JLabel("Contact"));
        form.add(contactField);
        form.add(new JLabel("Device type"));
        form.add(typeBox);
        form.add(new JLabel("Brand"));
        form.add(brandField);
        form.add(new JLabel("Model"));
        form.add(modelField);
        form.add(new JLabel("Storage GB (smartphone)"));
        form.add(storageField);
        form.add(new JLabel("Reported fault"));
        form.add(faultField);
        form.add(new JLabel("Technician"));
        form.add(techBox);
        form.add(new JLabel("Priority"));
        form.add(urgentBox);

        int answer = ModernDialog.confirm(this, form, "New repair intake", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        // Check that nothing is empty
        if (ownerField.getText().isBlank() || contactField.getText().isBlank()
                || brandField.getText().isBlank() || modelField.getText().isBlank()
                || faultField.getText().isBlank()) {
            throw new IllegalArgumentException("All intake fields are required.");
        }

        // Create the right kind of device (polymorphism: all are Device objects)
        String owner = ownerField.getText().trim();
        String brand = brandField.getText().trim();
        String model = modelField.getText().trim();
        Device device;
        if (typeBox.getSelectedIndex() == 1) {
            int gb = Integer.parseInt(storageField.getText().trim());
            if (gb <= 0) {
                throw new IllegalArgumentException("Storage must be positive.");
            }
            device = new SmartPhone(brand, model, owner, gb);
        } else if (typeBox.getSelectedIndex() == 2) {
            device = new Tablet(brand, model, owner);
        } else {
            device = new Phone(brand, model, owner);
        }

        Technician technician = shop.getTechnicians().get(techBox.getSelectedIndex());
        technician.diagnose(device, faultField.getText().trim());
        customerManager.register(owner, contactField.getText());

        RepairJob job = new RepairJob(shop.nextId(), device, technician, contactField.getText());
        job.setUrgent(urgentBox.isSelected());
        PhotoStore.delete(job.getJobId());   // a desktop order has no website photo (removes an old file with the same id)
        job.setPortalEmail(customerManager.emailFor(contactField.getText()));   // links the order to the customer's website account
        shop.addJob(job);
        save();
        notifyReceived(job);

        searchField.setText("");
        filterBox.setSelectedIndex(0);
        openPage(navJobs);
    }

    private void estimate() {
        RepairJob job = selectedJob();
        if (job.getStatusEnum() != RepairStatus.OPENED) {
            throw new IllegalStateException("Job already estimated.");
        }
        Device device = job.getDevice();

        // The list contains "Custom quotation" and every matching part that is in stock
        JComboBox<Object> partBox = new JComboBox<>();
        partBox.addItem("Custom quotation");
        for (SparePart part : shop.getParts()) {
            boolean matches = part.matches(device.getBrand(), device.getModel(), device.getFault());
            if (matches && part.stock > 0) {
                partBox.addItem(part);
            }
        }
        if (partBox.getItemCount() > 1) {
            partBox.setSelectedIndex(1);
        }

        JTextField partsField = new JTextField("0");
        JTextField labourField = new JTextField(String.valueOf(job.getTechnician().getLabourCharge()));
        JTextField taxField = new JTextField("5");

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Part / quotation"));
        form.add(partBox);
        form.add(new JLabel("Parts (PKR) - custom only"));
        form.add(partsField);
        form.add(new JLabel("Labour (PKR)"));
        form.add(labourField);
        form.add(new JLabel("Tax (%)"));
        form.add(taxField);

        int answer = ModernDialog.confirm(this, form, "Estimate: " + device.getName(), JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        // Find the parts cost: from the chosen part, or from the text field
        SparePart chosenPart = null;
        double partsCost;
        if (partBox.getSelectedItem() instanceof SparePart) {
            chosenPart = (SparePart) partBox.getSelectedItem();
            partsCost = chosenPart.price;
        } else {
            partsCost = Double.parseDouble(partsField.getText().trim());
        }
        double labour = Double.parseDouble(labourField.getText().trim());
        double tax = Double.parseDouble(taxField.getText().trim());
        if (partsCost < 0 || labour < 0 || tax < 0 || tax > 100) {
            throw new IllegalArgumentException("Invalid quotation.");
        }

        double total = (partsCost + labour) * (1 + tax / 100);
        String message = "Approve total PKR " + String.format("%,.2f", total) + "? Catalogue stock is issued now.";
        int ok = ModernDialog.confirm(this, message, "Confirm quotation", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        job.estimateCost(partsCost, labour, tax);
        if (chosenPart != null) {
            inventoryManager.reserve(job, chosenPart);
        }
        save();
        notifyEstimate(job);
        if (chosenPart != null) {
            int remaining = chosenPart.stock - 1;   // one piece was just taken for this repair
            if (remaining <= SparePart.LOW_STOCK_LIMIT) {
                StockWarning.afterPartUsed(this, chosenPart, remaining);
            }
        }
    }

    // The technician finishes the repair and chooses the completion date
    private void completeJob() {
        RepairJob job = selectedJob();
        if (job.getStatusEnum() != RepairStatus.ESTIMATED) {
            throw new IllegalStateException("Estimate the job first.");
        }
        LocalDate completed = askCompletionDate(job, LocalDate.now());
        if (completed == null) {
            return;   // the technician pressed Cancel
        }
        job.getTechnician().repair(job, completed);
        save();
        notifyCustomer(job);
    }

    // Lets the technician add or correct the completion date of a finished job
    private void changeCompletionDate() {
        RepairJob job = selectedJob();
        if (job.getStatusEnum() != RepairStatus.DONE) {
            throw new IllegalStateException("Complete the repair first.");
        }
        LocalDate start = job.getCompletionDate();
        if (start == null) {
            start = LocalDate.now();
        }
        LocalDate completed = askCompletionDate(job, start);
        if (completed == null) {
            return;
        }
        job.changeCompletionDate(completed);
        save();
    }

    // Asks for the date (yyyy-MM-dd). Returns null if the dialog was cancelled.
    private LocalDate askCompletionDate(RepairJob job, LocalDate start) {
        JTextField dateField = new JTextField(start.toString());
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Registered on"));
        form.add(new JLabel(job.getRegistrationDate().toString()));
        form.add(new JLabel("Completion date (yyyy-MM-dd)"));
        form.add(dateField);
        int answer = ModernDialog.confirm(this, form, "Completion date | Order #" + String.format("%04d", job.getJobId()),
                JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            return LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter the date like 2026-12-31 (year-month-day).");
        }
    }

    // Shows the photo that the customer uploaded on the website
    private void viewPhoto(RepairJob job) {
        if (!PhotoStore.exists(job.getJobId())) {
            throw new IllegalStateException("The customer did not upload a photo for this order.");
        }
        BufferedImage image = null;
        try {
            image = ImageIO.read(PhotoStore.fileFor(job.getJobId()));
        } catch (IOException e) {
            throw new IllegalStateException("The photo could not be opened: " + e.getMessage());
        }
        if (image == null) {
            throw new IllegalStateException("The photo file is not a valid image.");
        }
        // Make a big photo smaller so that it fits on the screen
        double scale = Math.min(1.0, Math.min(640.0 / image.getWidth(), 460.0 / image.getHeight()));
        int width = (int) (image.getWidth() * scale);
        int height = (int) (image.getHeight() * scale);
        Image small = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel picture = new JLabel(new ImageIcon(small));
        String title = "Customer photo | Order #" + String.format("%04d", job.getJobId())
                + " | " + job.getDevice().getName();
        ModernDialog.message(this, picture, title, JOptionPane.PLAIN_MESSAGE);
    }

    // Tells the customer that the phone was received
    private void notifyReceived(RepairJob job) {
        Notifier notifier = new Notifier();
        try {
            showNotice(job, notifier.sendReceived(job));
        } catch (IOException e) {
            showError(new Exception("The order is saved, but the customer message could not be saved: " + e.getMessage()));
        }
    }

    // Tells the customer that the estimate is ready
    private void notifyEstimate(RepairJob job) {
        Notifier notifier = new Notifier();
        try {
            showNotice(job, notifier.sendEstimate(job));
        } catch (IOException e) {
            showError(new Exception("The estimate is saved, but the customer message could not be saved: " + e.getMessage()));
        }
    }

    private void showNotice(RepairJob job, String message) {
        ModernDialog.message(this, "To: " + job.getContact() + "\n\n" + message,
                "Customer notified", JOptionPane.INFORMATION_MESSAGE);
    }

    // Tells the customer that the phone is repaired and ready to collect
    private void notifyCustomer(RepairJob job) {
        Notifier notifier = new Notifier();
        try {
            String message = notifier.sendReady(job);
            ModernDialog.message(this, "To: " + job.getContact() + "\n\n" + message,
                    "Customer notified", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            showError(new Exception("Repair is complete, but the customer message could not be saved: " + e.getMessage()));
        }
    }

    private void payment() {
        RepairJob job = selectedJob();

        JTextField discountField = new JTextField("0");
        JRadioButton cashButton = new JRadioButton(PaymentMethod.CASH.getLabel(), true);
        JRadioButton cardButton = new JRadioButton(PaymentMethod.CARD.getLabel());
        JRadioButton bankButton = new JRadioButton(PaymentMethod.BANK_TRANSFER.getLabel());
        ButtonGroup group = new ButtonGroup();   // only one radio button can be selected
        group.add(cashButton);
        group.add(cardButton);
        group.add(bankButton);
        JCheckBox receiptBox = new JCheckBox("Show receipt after payment", true);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Discount percentage (0-100). Records payment received locally."));
        form.add(discountField);
        form.add(new JLabel("Payment method"));
        form.add(cashButton);
        form.add(cardButton);
        form.add(bankButton);
        form.add(receiptBox);

        int answer = ModernDialog.confirm(this, form, "Payment", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        PaymentMethod method = PaymentMethod.CASH;
        if (cardButton.isSelected()) {
            method = PaymentMethod.CARD;
        } else if (bankButton.isSelected()) {
            method = PaymentMethod.BANK_TRANSFER;
        }
        double discount = Double.parseDouble(discountField.getText().trim());
        Payment payment = new Payment();
        payment.record(shop, job, discount, method);   // also writes the payment in the permanent ledger
        save();
        if (receiptBox.isSelected()) {
            showReceipt(job);
        }
    }

    private void showReceipt(RepairJob job) {
        if (!job.getStatus().equals("Done")) {
            throw new IllegalStateException("Complete repair before generating receipt.");
        }
        Invoice invoice = new Invoice();
        String text = invoice.text(job);
        ReceiptView view = new ReceiptView(job);

        String[] options = {"Close", "Save text", "Print"};
        int choice = ModernDialog.options(this, view, "Repair receipt", options);
        if (choice == 1) {
            saveReceiptFile(job, text);
        } else if (choice == 2) {
            try {
                JTextArea area = new JTextArea(text);
                area.setFont(new Font("Monospaced", Font.PLAIN, 12));
                area.print();
            } catch (Exception e) {
                showError(e);
            }
        }
    }

    private void saveReceiptFile(RepairJob job, String text) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("receipt-" + job.getJobId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.exists()) {
            int answer = ModernDialog.confirm(this, "Overwrite file?");
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            FileWriter writer = new FileWriter(file);
            writer.write(text);
            writer.close();
        } catch (IOException e) {
            showError(new Exception("Could not save the receipt: " + e.getMessage()));
        }
    }

    private void cancelJob() {
        RepairJob job = selectedJob();
        int answer = ModernDialog.confirm(this, "Cancel selected repair?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            inventoryManager.cancel(job);
            save();
        }
    }

    private void deleteOrder() {
        if (!admin) {
            throw new SecurityException("Admin access required.");
        }
        RepairJob job = selectedJob();
        String warning = "Permanently delete order #" + job.getJobId() + "?";
        if (job.isPaid()) {
            warning = warning + "\nPaid order: no refund is issued. Its payment stays in the permanent payment ledger.";
        }
        int answer = ModernDialog.confirm(this, warning, "Delete order", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            shop.deleteJob(job);
            save();
        }
    }

    // ---------------------------------------------------------------
    // Employees page (admin only)
    // ---------------------------------------------------------------
    private void showEmployees() {
        if (!admin) {
            throw new SecurityException("Admin access required.");
        }
        JPanel panel = Theme.panel(new BorderLayout(0, 16));
        panel.add(heading("Employee accounts", "Manage who can sign in to the system."), BorderLayout.NORTH);

        DefaultTableModel empModel = new DefaultTableModel(new String[]{"Username", "ID", "Experience (years)"}, 0);
        for (staff.Employee e : shop.getEmployees()) {
            empModel.addRow(new Object[]{e.getUsername(), e.getId(), e.getExperienceYears()});
        }
        employeeTable = new JTable(empModel);
        Theme.styleTable(employeeTable);
        panel.add(Theme.scroll(employeeTable), BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        btnAddEmployee = makeButton("Add employee");
        btnRemoveEmployee = makeButton("Remove employee");
        buttons.add(btnAddEmployee);
        buttons.add(btnRemoveEmployee);
        panel.add(buttons, BorderLayout.SOUTH);

        display(panel);
    }

    private void addEmployee() {
        JTextField nameField = new JTextField(18);
        JPasswordField passwordField = new JPasswordField(18);
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Username"));
        form.add(nameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        JTextField expField = new JTextField(18);
        form.add(new JLabel("Experience (years)"));
        form.add(expField);
        int answer = ModernDialog.confirm(this, form, "New employee", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            int years = Integer.parseInt(expField.getText().trim());
            shop.addEmployee(nameField.getText(), new String(passwordField.getPassword()), years);
            save();
            showEmployees();
        }
    }

    private void removeEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select an employee first.");
        }
        String name = (String) employeeTable.getValueAt(row, 0);
        int answer = ModernDialog.confirm(this, "Remove access for " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            shop.removeEmployee(name);
            save();
            showEmployees();
        }
    }

    // ---------------------------------------------------------------
    // File menu and Help menu
    // ---------------------------------------------------------------
    private void exportRepairs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("repairs.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            TextFiles.exportRepairs(shop, chooser.getSelectedFile());
            ModernDialog.message(this, "Repairs saved to " + chooser.getSelectedFile().getName());
        } catch (IOException e) {
            showError(new Exception("Could not write the file: " + e.getMessage()));
        }
    }

    private void importCustomers() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            ImportResult<Customer> result = TextFiles.importCustomers(chooser.getSelectedFile());
            for (Customer c : result.getItems()) {
                customerManager.register(c.getName(), c.getContact());
            }
            save();
            String text = "Valid customers read: " + result.getItems().size()
                    + "\nLines skipped: " + result.getSkipped()
                    + "\n\nFile format: one customer per line  ->  name,contact";
            JTextArea summary = new JTextArea(text, 5, 32);
            summary.setEditable(false);
            ModernDialog.message(this, summary, "Import finished", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            showError(new Exception("Could not read the file: " + e.getMessage()));
        }
    }

    private void showAbout() {
        String text = "FixMyPhone Studio\nA repair shop management system.\nLogged in as: " + username;
        JTextArea about = new JTextArea(text, 4, 30);
        about.setEditable(false);
        ModernDialog.message(this, about, "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
