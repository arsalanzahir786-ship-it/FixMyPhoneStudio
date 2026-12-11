package finance;

import repair.RepairJob;
import repair.RepairShop;

public class Payment {
    // Marks the job as paid and writes the payment in the permanent ledger of the shop.
    public void record(RepairShop shop, RepairJob job, double discount, PaymentMethod method) {
        job.pay(discount);
        job.setPaymentMethod(method.getLabel());
        shop.addLedgerEntry(job, method);
    }
}
