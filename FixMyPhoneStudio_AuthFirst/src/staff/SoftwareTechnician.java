package staff;

import devices.*;
import contracts.*;
import repair.RepairJob;

public class SoftwareTechnician extends Technician {
    private static final long serialVersionUID = 1875038854106487446L;
    public SoftwareTechnician(String name, int experienceYears) {
        super(name, experienceYears);
    }

    @Override
    public double getLabourCharge() {
        return labourOrDefault(300 + experienceYears * 30);
    }

    @Override
    public void showRole() {
        System.out.println(getName() + " is a Software Technician.");
    }

    @Override
    public void showSummary() {
        super.showSummary();
        System.out.println("Specialty: software and updates.");
    }
}
