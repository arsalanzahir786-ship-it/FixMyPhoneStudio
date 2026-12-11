package staff;

import devices.*;
import contracts.*;
import repair.RepairJob;

public class ScreenTechnician extends Technician {
    private static final long serialVersionUID = 364369113198383231L;
    public ScreenTechnician(String name, int experienceYears) {
        super(name, experienceYears);
    }

    @Override
    public double getLabourCharge() {
        return labourOrDefault(500 + experienceYears * 50);
    }

    @Override
    public void showRole() {
        System.out.println(getName() + " is a Screen & Hardware Technician.");
    }

    @Override
    public void showSummary() {
        super.showSummary();
        System.out.println("Specialty: screens and batteries.");
    }
}
