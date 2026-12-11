package devices;

public class SmartPhone extends Phone {
    private int storageGB;

    public SmartPhone(String brand, String model, String ownerName, int storageGB) {
        super(brand, model, ownerName);
        this.storageGB = storageGB;
    }

    @Override
    public double getPartsCost() {
        return super.getPartsCost() + 1000;    
    }

    @Override
    public void showType() {
        super.showType();
        System.out.println("It is a SmartPhone with " + storageGB + " GB storage.");
    }
}
