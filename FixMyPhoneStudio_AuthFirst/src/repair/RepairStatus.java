package repair;

// Enum: the fixed list of stages a repair job can be in.
public enum RepairStatus {
    OPENED("Opened"),
    ESTIMATED("Estimated"),
    DONE("Done"),
    CANCELLED("Cancelled");

    private final String label;

    RepairStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Finds the enum value that matches the text stored in a job.
    public static RepairStatus fromLabel(String text) {
        for (RepairStatus s : values()) {
            if (s.label.equals(text)) return s;
        }
        throw new IllegalArgumentException("Unknown status: " + text);
    }

    @Override
    public String toString() {
        return label;
    }
}
