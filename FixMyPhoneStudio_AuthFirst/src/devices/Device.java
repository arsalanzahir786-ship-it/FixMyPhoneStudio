package devices;

public abstract class Device implements java.io.Serializable {
    
    private String brand;
    private String model;
    private String ownerName;
    private String fault = "Not diagnosed";
    private boolean repaired = false;
    protected String type = "Device";          

    public Device(String brand, String model, String ownerName) {
        this.brand = brand;
        this.model = model;
        this.ownerName = ownerName;
    }

    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getFault() { return fault; }
    public void setFault(String fault) { this.fault = fault; }
    public boolean isRepaired() { return repaired; }
    public void setRepaired(boolean repaired) { this.repaired = repaired; }

    public String getName() {
        return brand + " " + model;
    }

    public abstract double getPartsCost();
    public abstract void showType();

    public void showInfo() {
        System.out.println("Device: " + getName() + " | Owner: " + ownerName
                + " | Fault: " + fault);
    }
}
