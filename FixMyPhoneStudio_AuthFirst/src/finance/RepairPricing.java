package finance;

public class RepairPricing {
    public static double total(double parts, double labour, double tax, double discount) {
        return (parts + labour) * (1 + tax / 100) * (1 - discount / 100);
    }
}
