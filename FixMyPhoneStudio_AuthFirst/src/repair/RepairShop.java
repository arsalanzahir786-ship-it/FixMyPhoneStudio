package repair;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import customers.Customer;
import finance.LedgerEntry;
import finance.PaymentMethod;
import inventory.InventoryManager;
import inventory.SparePart;
import staff.Employee;
import staff.ScreenTechnician;
import staff.SoftwareTechnician;
import staff.Technician;
import storage.DataStore;

// RepairShop keeps all the data of the shop: jobs, technicians, parts, customers and employees.
public class RepairShop implements Serializable {
    private static final long serialVersionUID = 1097112116623772984L;
    public static final String SHOP_NAME = "FixMyPhone";

    private final List<RepairJob> jobs = new ArrayList<>();
    private final List<Technician> technicians = new ArrayList<>();
    private int nextId = 1;
    private List<Customer> customers = new ArrayList<>();
    private List<SparePart> parts = new ArrayList<>();
    private Map<String, String> employees = new LinkedHashMap<>();   // username -> hashed password
    private Map<String, Employee> employeeInfo = new LinkedHashMap<>();   // username -> id + experience
    private int nextEmployeeId = 1;
    private List<LedgerEntry> ledger = new ArrayList<>();   // permanent payment record (null in very old save files)

    public RepairShop() {
        technicians.add(new ScreenTechnician("Usman", 4));
        technicians.add(new SoftwareTechnician("Bilal", 2));
    }

    // ---------- Jobs ----------
    public int nextId() {
        int id = nextId;
        nextId++;
        return id;
    }

    public void addJob(RepairJob job) {
        jobs.add(job);
    }

    public List<RepairJob> getJobs() {
        return Collections.unmodifiableList(jobs);
    }

    public void deleteJob(RepairJob job) {
        if (!jobs.contains(job)) {
            throw new IllegalArgumentException("Order not found.");
        }
        String status = job.getStatus();
        if (status.equals("Opened") || status.equals("Estimated")) {
            InventoryManager manager = new InventoryManager(this);
            manager.cancel(job);   // gives the reserved part back to stock
        }
        jobs.remove(job);
        storage.PhotoStore.delete(job.getJobId());   // the website photo of this job is not needed any more
    }

    // ---------- Payment ledger ----------
    // The ledger is never shortened: deleting an order does not delete its payment.
    private List<LedgerEntry> ledgerList() {
        if (ledger == null) {
            // Save file from an older version: build the ledger from the orders that are already paid.
            ledger = new ArrayList<>();
            for (RepairJob job : jobs) {
                if (job.isPaid()) {
                    PaymentMethod method = PaymentMethod.fromLabel(job.getPaymentMethod());
                    ledger.add(new LedgerEntry(ledger.size() + 1, job, method));
                }
            }
        }
        return ledger;
    }

    public List<LedgerEntry> getLedger() {
        return Collections.unmodifiableList(ledgerList());
    }

    public void addLedgerEntry(RepairJob job, PaymentMethod method) {
        List<LedgerEntry> list = ledgerList();
        list.add(new LedgerEntry(list.size() + 1, job, method));
    }

    public double getLedgerTotal() {
        double sum = 0;
        for (LedgerEntry entry : ledgerList()) {
            sum = sum + entry.getAmount();
        }
        return sum;
    }

    // ---------- Technicians ----------
    public List<Technician> getTechnicians() {
        return Collections.unmodifiableList(technicians);
    }

    public void addTechnician(Technician t) {
        technicians.add(t);
    }

    public void removeTechnician(Technician technician) {
        for (RepairJob job : jobs) {
            boolean sameTechnician = (job.getTechnician() == technician);
            boolean pending = job.getStatus().equals("Opened") || job.getStatus().equals("Estimated");
            if (sameTechnician && pending) {
                throw new IllegalStateException("Complete or cancel pending repairs before removing this technician.");
            }
        }
        technicians.remove(technician);
    }

    // ---------- Customers ----------
    public List<Customer> getCustomers() {
        if (customers == null) {   // very old save files do not have this list
            customers = new ArrayList<>();
        }
        return customers;
    }

    // ---------- Spare parts ----------
    public List<SparePart> getParts() {
        if (parts == null) {   // very old save files do not have this list
            parts = new ArrayList<>();
        }
        return Collections.unmodifiableList(parts);
    }

    // index = -1 adds a new part, otherwise the part at that index is replaced
    public void putPart(int index, SparePart part) {
        getParts();
        for (int i = 0; i < parts.size(); i++) {
            SparePart old = parts.get(i);
            boolean sameModel = old.matches(part.brand, part.model, part.fault);
            boolean sameQuality = old.quality.equalsIgnoreCase(part.quality);
            if (i != index && sameModel && sameQuality) {
                throw new IllegalArgumentException("Part already exists.");
            }
        }
        if (index < 0) {
            parts.add(part);
        } else {
            parts.set(index, part);
        }
    }

    public void removePart(int index) {
        getParts();
        parts.remove(index);
    }

    // All parts that are out of stock or about to run out (stock 0, 1 or 2)
    public List<SparePart> getLowStockParts() {
        List<SparePart> low = new ArrayList<>();
        for (SparePart p : getParts()) {
            if (p.isLowStock()) {
                low.add(p);
            }
        }
        return low;
    }

    // Takes one piece of the part out of stock
    public void consumePart(SparePart part) {
        int i = getParts().indexOf(part);
        if (i < 0 || part.stock <= 0) {
            throw new IllegalStateException("Part unavailable.");
        }
        SparePart updated = new SparePart(part.brand, part.model, part.fault, part.quality, part.price, part.stock - 1);
        parts.set(i, updated);
    }

    // ---------- Employees and login ----------
    private Map<String, String> employeeAccounts() {
        if (employees == null) {   // very old save files do not have this map
            employees = new LinkedHashMap<>();
        }
        return employees;
    }

    // Employee details (id, experience). Accounts from older save files get an id here.
    public List<Employee> getEmployees() {
        if (employeeInfo == null) {
            employeeInfo = new LinkedHashMap<>();
        }
        List<Employee> list = new ArrayList<>();
        for (String username : employeeAccounts().keySet()) {
            Employee e = employeeInfo.get(username);
            if (e == null) {
                e = new Employee(username, newEmployeeId(), 0);
                employeeInfo.put(username, e);
            }
            list.add(e);
        }
        return list;
    }

    private String newEmployeeId() {
        if (nextEmployeeId < 1) nextEmployeeId = 1;
        return String.format("EMP-%03d", nextEmployeeId++);
    }

    public Set<String> getEmployeeNames() {
        return Collections.unmodifiableSet(employeeAccounts().keySet());
    }

    public void addEmployee(String username, String password) {
        addEmployee(username, password, 0);
    }

    public void addEmployee(String username, String password, int experienceYears) {
        username = username.trim().toLowerCase();
        if (experienceYears < 0 || experienceYears > 70) {
            throw new IllegalArgumentException("Enter valid experience (0-70 years).");
        }
        if (username.isBlank() || username.equals("admin") || password.length() < 6) {
            throw new IllegalArgumentException("Use a unique username and at least 6 password characters.");
        }
        if (employeeAccounts().containsKey(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        employeeAccounts().put(username, DataStore.hashPassword(password));
        getEmployees();   // make sure the info map exists
        employeeInfo.put(username, new Employee(username, newEmployeeId(), experienceYears));
    }

    public void removeEmployee(String username) {
        employeeAccounts().remove(username);
        if (employeeInfo != null) employeeInfo.remove(username);
    }

    public boolean login(String username, String password) {
        username = username.trim().toLowerCase();
        if (username.equals("admin")) {
            return password.equals("Admin@123");
        }
        String savedHash = employeeAccounts().get(username);
        return DataStore.hashPassword(password).equals(savedHash);
    }

    public static void showShopName() {
        System.out.println(SHOP_NAME);
    }
}
