package devices;

public class Phone extends Device {
    protected String type = "Phone";           

    public Phone(String brand, String model, String ownerName) {
        super(brand, model, ownerName);        
    }

    @Override
    public double getPartsCost() {
        return 1500;
    }

    @Override
    public void showType() {
        System.out.println(getName() + " is a Phone.");
    }

    public void showTypes() {
        System.out.println("type = " + type + " | super.type = " + super.type);
    }

    @Override
    public void showInfo() {
        super.showInfo();                      
        System.out.println("Repaired: " + isRepaired());
    }
}
