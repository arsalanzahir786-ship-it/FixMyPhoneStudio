package finance;

import repair.RepairJob;

public class Invoice {
    public String text(RepairJob job) {
        return job.getReceiptText() + System.lineSeparator() + "Payment method: " + job.getPaymentMethod();
    }
}
