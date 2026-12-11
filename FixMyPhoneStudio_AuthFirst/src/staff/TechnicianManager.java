package staff;

import repair.RepairShop;
public class TechnicianManager {
    private final RepairShop shop;
    public TechnicianManager(RepairShop shop) { this.shop = shop; }
    public String specialty(Technician t) {
        return t instanceof ScreenTechnician ? "Hardware Specialist" : "Software Specialist";
    }
    public void update(Technician t, String name, double labour) { t.updateDetails(name, labour); }
    public void delete(Technician t) { shop.removeTechnician(t); }
}
