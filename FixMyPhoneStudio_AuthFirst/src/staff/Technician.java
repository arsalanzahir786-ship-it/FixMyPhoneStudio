package staff;

import devices.*;
import contracts.*;
import repair.RepairJob;

// Hybrid inheritance: Technician implements two interfaces (multiple inheritance)
// and also has two subclasses (hierarchical inheritance).
public abstract class Technician implements Diagnosable, Chargeable, java.io.Serializable {
    private static final long serialVersionUID = -4091968632426922844L;
    private Double customLabour;
    private String name;

    public void updateDetails(String name, double labour) {
        if (name == null || name.isBlank() || labour < MIN_LABOUR) {
            throw new IllegalArgumentException("Enter a valid name and labour charge.");
        }
        this.name = name.trim();
        this.customLabour = labour;
    }

    protected double labourOrDefault(double defaultCharge) {
        if (customLabour == null) {
            return defaultCharge;
        }
        return customLabour;
    }

    private int jobsDone;
    protected int experienceYears;

    public Technician(String name, int experienceYears) {
        this.name = name;
        this.experienceYears = experienceYears;
        this.jobsDone = 0;
    }

    public String getName() { return name; }
    public int getJobsDone() { return jobsDone; }
    public int getExperienceYears() { return experienceYears; }

    public abstract void showRole();

    public final void clockIn() {
        System.out.println(name + " clocked in.");
    }

    public void diagnose(Device d, String fault) {
        d.setFault(fault);
        System.out.println(name + " diagnosed " + d.getName() + ": " + fault);
    }

    public void diagnose(Device d) {
        diagnose(d, DEFAULT_FAULT);
    }

    public void repair(RepairJob job) {
        if (job.getTechnician() != this) throw new IllegalStateException("Wrong technician assigned.");
        job.markDone();
        jobsDone++;
    }

    // The technician chooses the completion date
    public void repair(RepairJob job, java.time.LocalDate completed) {
        if (job.getTechnician() != this) throw new IllegalStateException("Wrong technician assigned.");
        job.markDone(completed);
        jobsDone++;
    }

    public void showSummary() {
        System.out.println(name + " completed " + jobsDone + " jobs.");
    }
}
