package finance;

import repair.RepairJob;
import java.io.Serializable;
import java.time.LocalDate;

// One line of the permanent payment ledger.
// It keeps its own copy of the details (customer, device, amount), so the entry stays
// correct even after the repair order is deleted.
public class LedgerEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String NOT_RECORDED = "Not recorded";

    private final int entryId;
    private final LocalDate date;
    private final int jobId;
    private final String customer;
    private final String contact;
    private final String device;
    private final PaymentMethod method;   // null for old payments whose method was not saved
    private final double amount;

    // Create the entry after job.pay(), so that the bill already includes the discount.
    public LedgerEntry(int entryId, RepairJob job, PaymentMethod method) {
        this.entryId = entryId;
        this.date = job.getPaidDate();
        this.jobId = job.getJobId();
        this.customer = job.getDevice().getOwnerName();
        this.contact = job.getContact();
        this.device = job.getDevice().getName();
        this.method = method;
        this.amount = job.getBill();
    }

    public int getEntryId() { return entryId; }
    public LocalDate getDate() { return date; }
    public int getJobId() { return jobId; }
    public String getCustomer() { return customer; }
    public String getContact() { return contact; }
    public String getDevice() { return device; }
    public double getAmount() { return amount; }

    // Cash, Card, Online or "Not recorded"
    public String getMethodName() {
        if (method == null) {
            return NOT_RECORDED;
        }
        return method.getShortName();
    }
}
