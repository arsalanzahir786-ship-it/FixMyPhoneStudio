package inventory;

import repair.RepairJob;
import repair.RepairShop;

public class InventoryManager {
    private RepairShop shop;

    public InventoryManager(RepairShop shop) {
        this.shop = shop;
    }

    // Takes the part out of stock and remembers it in the job
    public void reserve(RepairJob job, SparePart part) {
        shop.consumePart(part);
        job.setReservedPart(part);
    }

    // Cancels the job and puts the reserved part back into stock
    public void cancel(RepairJob job) {
        job.cancel();
        SparePart part = job.getReservedPart();
        if (part == null) {
            return;
        }
        for (int i = 0; i < shop.getParts().size(); i++) {
            SparePart p = shop.getParts().get(i);
            boolean sameModel = p.matches(part.brand, part.model, part.fault);
            boolean sameQuality = p.quality.equalsIgnoreCase(part.quality);
            if (sameModel && sameQuality) {
                SparePart more = new SparePart(p.brand, p.model, p.fault, p.quality, p.price, p.stock + 1);
                shop.putPart(i, more);
                job.setReservedPart(null);
                return;
            }
        }
        // The part was deleted from the catalogue, so add it again with stock 1
        SparePart again = new SparePart(part.brand, part.model, part.fault, part.quality, part.price, 1);
        shop.putPart(-1, again);
        job.setReservedPart(null);
    }
}
