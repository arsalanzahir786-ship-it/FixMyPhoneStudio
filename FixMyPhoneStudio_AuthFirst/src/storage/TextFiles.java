package storage;

import customers.Customer;
import finance.LedgerEntry;
import finance.PaymentMethod;
import finance.RevenueReport;
import repair.RepairJob;
import repair.RepairShop;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// File handling with FileWriter / BufferedWriter and FileReader / BufferedReader.
public class TextFiles {

    // Writes every repair job as one line of a CSV (text) file.
    public static void exportRepairs(RepairShop shop, File file) throws IOException {
        BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(file));
            out.write("Job ID,Customer,Contact,Device,Fault,Technician,Status,Registered,Completed,Priority,Bill (PKR),Payment");
            out.newLine();
            for (RepairJob job : shop.getJobs()) {
                String priority = "Normal";
                if (job.isUrgent()) {
                    priority = "Urgent";
                }
                String completed = "";
                if (job.getCompletionDate() != null) {
                    completed = job.getCompletionDate().toString();
                }
                String line = job.getJobId() + ","
                        + csv(job.getDevice().getOwnerName()) + ","
                        + csv(job.getContact()) + ","
                        + csv(job.getDevice().getName()) + ","
                        + csv(job.getDevice().getFault()) + ","
                        + csv(job.getTechnician().getName()) + ","
                        + job.getStatus() + ","
                        + job.getRegistrationDate() + ","
                        + completed + ","
                        + priority + ","
                        + String.format("%.2f", job.getBill()) + ","
                        + csv(job.getPaymentMethod());
                out.write(line);
                out.newLine();
            }
        } finally {
            // finally always runs, so the file is closed even if writing failed
            if (out != null) {
                out.close();
            }
        }
    }

    // Writes the revenue record (daily, monthly and yearly) to a CSV (text) file.
    public static void exportRevenue(RepairShop shop, File file) throws IOException {
        BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(file));
            out.write("Type,Period,Paid jobs,Revenue (PKR)");
            out.newLine();
            for (RevenueReport.Period period : RevenueReport.Period.values()) {
                RevenueReport report = new RevenueReport(shop, period);
                for (String key : report.periods()) {
                    out.write(period.getLabel() + "," + key + "," + report.jobsFor(key) + ","
                            + String.format("%.2f", report.revenueFor(key)));
                    out.newLine();
                }
            }
            // total money received with each payment method (all time)
            RevenueReport all = new RevenueReport(shop, RevenueReport.Period.YEARLY);
            for (PaymentMethod method : PaymentMethod.values()) {
                String name = method.getShortName();
                out.write("Payment method," + name + "," + all.methodCount(name) + ","
                        + String.format("%.2f", all.methodTotal(name)));
                out.newLine();
            }
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    // Writes the whole payment ledger (every payment ever received) to a CSV (text) file.
    public static void exportLedger(RepairShop shop, File file) throws IOException {
        BufferedWriter out = null;
        try {
            out = new BufferedWriter(new FileWriter(file));
            out.write("Entry,Date,Order,Customer,Contact,Device,Method,Amount (PKR),Order status");
            out.newLine();
            for (LedgerEntry entry : shop.getLedger()) {
                String orderStatus = "Deleted";
                for (RepairJob job : shop.getJobs()) {
                    if (job.getJobId() == entry.getJobId()) {
                        orderStatus = "Active";
                    }
                }
                out.write(entry.getEntryId() + "," + entry.getDate() + "," + entry.getJobId() + ","
                        + csv(entry.getCustomer()) + "," + csv(entry.getContact()) + ","
                        + csv(entry.getDevice()) + "," + entry.getMethodName() + ","
                        + String.format("%.2f", entry.getAmount()) + "," + orderStatus);
                out.newLine();
            }
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    // Reads customers from a text file. Each line must look like:  name,contact
    public static ImportResult<Customer> importCustomers(File file) throws IOException {
        ImportResult<Customer> result = new ImportResult<>();
        BufferedReader in = new BufferedReader(new FileReader(file));
        try {
            String line = in.readLine();
            while (line != null) {
                readCustomerLine(line, result);
                line = in.readLine();
            }
        } finally {
            in.close();
        }
        return result;
    }

    private static void readCustomerLine(String line, ImportResult<Customer> result) {
        if (line.isBlank()) {
            return;
        }
        String[] parts = line.split(",");
        if (parts.length < 2) {
            result.skip();
            return;
        }
        try {
            result.add(new Customer(parts[0], parts[1]));
        } catch (IllegalArgumentException e) {
            result.skip();   // the name or the contact was empty
        }
    }

    // Puts quotes around a text value so commas inside it do not break the CSV.
    private static String csv(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
