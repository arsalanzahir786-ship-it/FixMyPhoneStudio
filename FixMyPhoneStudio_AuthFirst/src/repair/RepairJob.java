package repair;

import devices.Device;
import inventory.SparePart;
import finance.RepairPricing;
import staff.Technician;
import java.io.Serializable;
import java.time.LocalDate;

// One repair of one device. The status moves: Opened -> Estimated -> Done (or Cancelled).
public class RepairJob implements Serializable {
    private static final long serialVersionUID = 706814426425607833L;
    public static final double TAX_PERCENT = 5;

    private final int jobId;
    private final Device device;
    private final Technician technician;
    private final String contact;
    private final LocalDate date = LocalDate.now();

    private double cost;
    private double discount;
    private Double quotedParts;    // Double (not double) so that "null" means "not quoted yet"
    private Double quotedLabour;
    private Double quotedTax;
    private String status = RepairStatus.OPENED.getLabel();
    private boolean urgent;
    private boolean paid;
    private SparePart reservedPart;
    private String paymentMethod;
    private LocalDate completionDate;   // set by the technician when the repair is finished (null until then)
    private LocalDate paidDate;     // the day the payment was recorded (null for old saved jobs)
    private String portalEmail;     // website account that owns this job (null = walk-in customer)

    public RepairJob(int id, Device device, Technician technician, String contact) {
        this.jobId = id;
        this.device = device;
        this.technician = technician;
        this.contact = contact;
    }

    // ---------- Getters and setters ----------
    public int getJobId() { return jobId; }
    public Device getDevice() { return device; }
    public Technician getTechnician() { return technician; }
    public String getContact() { return contact; }
    public LocalDate getDate() { return date; }

    // The day the order was registered (at the desk, or when the customer booked on the website)
    public LocalDate getRegistrationDate() { return date; }

    // The day the repair was finished (null if not finished, or finished in an older version)
    public LocalDate getCompletionDate() { return completionDate; }
    public double getCost() { return cost; }
    public double getDiscount() { return discount; }
    public boolean isPaid() { return paid; }

    public String getStatus() { return status; }
    public RepairStatus getStatusEnum() { return RepairStatus.fromLabel(status); }

    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }

    public SparePart getReservedPart() { return reservedPart; }
    public void setReservedPart(SparePart part) { reservedPart = part; }

    public String getPortalEmail() { return portalEmail; }
    public void setPortalEmail(String email) { portalEmail = email; }

    // The day the money was received. Jobs paid before this field existed use their intake date.
    public LocalDate getPaidDate() {
        if (paidDate == null) {
            return date;
        }
        return paidDate;
    }

    public String getPaymentMethod() {
        if (paymentMethod == null) {
            return "Not recorded";
        }
        return paymentMethod;
    }
    public void setPaymentMethod(String method) { paymentMethod = method; }

    // Nested (static) class: a small helper that adds parts and labour
    public static class Estimate {
        private double parts;
        private double labour;

        public Estimate(double parts, double labour) {
            this.parts = parts;
            this.labour = labour;
        }

        public double total() {
            return parts + labour;
        }
    }

    // Method overloading: two versions of estimateCost
    public void estimateCost() {
        estimateCost(device.getPartsCost(), technician.getLabourCharge(), TAX_PERCENT);
    }

    public void estimateCost(double parts, double labour, double tax) {
        if (parts < 0 || labour < 0 || tax < 0 || tax > 100) {
            throw new IllegalArgumentException("Invalid quotation.");
        }
        if (getStatusEnum() != RepairStatus.OPENED) {
            throw new IllegalStateException("Job already estimated.");
        }
        if (device.getFault().equals("Not diagnosed")) {
            throw new IllegalStateException("Diagnose first.");
        }
        // Auto-boxing: the double values are converted to Double objects here
        quotedParts = parts;
        quotedLabour = labour;
        quotedTax = tax;
        Estimate estimate = new Estimate(parts, labour);
        cost = estimate.total();
        status = RepairStatus.ESTIMATED.getLabel();
    }

    // Method overloading: finish the job today, or on a date chosen by the technician
    public void markDone() {
        markDone(LocalDate.now());
    }

    public void markDone(LocalDate completed) {
        if (getStatusEnum() != RepairStatus.ESTIMATED) {
            throw new IllegalStateException("Estimate the job first.");
        }
        checkCompletionDate(completed);
        status = RepairStatus.DONE.getLabel();
        completionDate = completed;
        device.setRepaired(true);
    }

    // Lets the technician correct (or add) the completion date of a finished job
    public void changeCompletionDate(LocalDate completed) {
        if (getStatusEnum() != RepairStatus.DONE) {
            throw new IllegalStateException("Only a completed job has a completion date.");
        }
        checkCompletionDate(completed);
        completionDate = completed;
    }

    private void checkCompletionDate(LocalDate completed) {
        if (completed == null) {
            throw new IllegalArgumentException("Enter the completion date.");
        }
        if (completed.isBefore(date)) {
            throw new IllegalArgumentException("The completion date cannot be before the registration date (" + date + ").");
        }
        if (completed.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The completion date cannot be in the future.");
        }
    }

    public void cancel() {
        RepairStatus current = getStatusEnum();
        if (current != RepairStatus.OPENED && current != RepairStatus.ESTIMATED) {
            throw new IllegalStateException("Cannot cancel this job.");
        }
        status = RepairStatus.CANCELLED.getLabel();
    }

    // Method overloading: bill with the saved discount, or with a given discount
    public double getBill() {
        return getBill(discount);
    }

    public double getBill(double percent) {
        return RepairPricing.total(cost, 0, getTax(), percent);
    }

    public void pay(double percent) {
        if (getStatusEnum() != RepairStatus.DONE || paid) {
            throw new IllegalStateException("Only unpaid completed jobs can be paid.");
        }
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Discount must be 0-100.");
        }
        discount = percent;
        paid = true;
        paidDate = LocalDate.now();
    }

    // Auto-unboxing: the Double object is converted back to a double
    public double getTax() {
        if (quotedTax == null) {
            return TAX_PERCENT;
        }
        return quotedTax;
    }

    public double getQuotedParts() {
        if (quotedParts == null) {
            return device.getPartsCost();
        }
        return quotedParts;
    }

    public double getQuotedLabour() {
        if (quotedLabour == null) {
            return cost - getQuotedParts();
        }
        return quotedLabour;
    }

    public String getReceiptText() {
        Receipt receipt = new Receipt();
        return receipt.text();
    }

    // Nested (inner) class: it can use the fields of the RepairJob directly
    public class Receipt {
        public String text() {
            String nl = System.lineSeparator();
            String result = "FIXMYPHONE | REPAIR RECEIPT" + nl + nl;
            result = result + "Job: #" + String.format("%04d", jobId) + nl;
            result = result + "Registered: " + date + nl;
            if (completionDate != null) {
                result = result + "Completed: " + completionDate + nl;
            }
            result = result + "Customer: " + device.getOwnerName() + nl;
            result = result + "Contact: " + contact + nl;
            result = result + "Device: " + device.getName() + nl;
            result = result + "Fault: " + device.getFault() + nl;
            result = result + "Technician: " + technician.getName() + nl;
            result = result + "Status: " + status + nl + nl;
            result = result + "Parts: PKR " + String.format("%.2f", getQuotedParts()) + nl;
            result = result + "Labour: PKR " + String.format("%.2f", getQuotedLabour()) + nl;
            result = result + "Tax: " + String.format("%.2f", getTax()) + "%" + nl;
            result = result + "Discount: " + String.format("%.2f", discount) + "%" + nl;
            result = result + "Total: PKR " + String.format("%.2f", getBill()) + nl;
            if (paid) {
                result = result + "Payment: PAID" + nl + nl;
            } else {
                result = result + "Payment: UNPAID" + nl + nl;
            }
            result = result + "Thank you for choosing FixMyPhone.";
            return result;
        }

        public void print() {
            System.out.println(text());
        }
    }
}
