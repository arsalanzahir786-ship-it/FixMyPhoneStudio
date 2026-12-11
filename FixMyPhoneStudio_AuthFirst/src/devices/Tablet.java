package devices;

public class Tablet extends Device {
    public Tablet(String brand, String model, String ownerName) {
        super(brand, model, ownerName);
    }

    @Override
    public double getPartsCost() {
        return 2500;
    }

    @Override
    public void showType() {
        System.out.println(getName() + " is a Tablet.");
    }
}
