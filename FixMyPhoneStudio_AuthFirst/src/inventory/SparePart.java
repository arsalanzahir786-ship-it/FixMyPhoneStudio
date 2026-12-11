package inventory;

import java.io.Serializable;

public class SparePart implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String brand, model, fault, quality;
    public final double price;
    public final int stock;

    // A part with this many pieces (or fewer) left is "about to run out"
    public static final int LOW_STOCK_LIMIT = 2;

    public SparePart(String brand, String model, String fault, String quality, double price, int stock) {
        if (brand.isBlank() || model.isBlank() || fault.isBlank() || quality.isBlank()
                || price < 0 || stock < 0) {
            throw new IllegalArgumentException("Invalid part details.");
        }
        this.brand = brand.trim();
        this.model = model.trim();
        this.fault = fault.trim();
        this.quality = quality.trim();
        this.price = price;
        this.stock = stock;
    }

    public boolean matches(String b, String m, String f) {
        return brand.equalsIgnoreCase(b.trim()) && model.equalsIgnoreCase(m.trim())
                && fault.equalsIgnoreCase(f.trim());
    }

    // true when the stock is 0
    public boolean isOutOfStock() {
        return stock <= 0;
    }

    // true when only a few pieces are left (0, 1 or 2) and the admin should order more
    public boolean isLowStock() {
        return stock <= LOW_STOCK_LIMIT;
    }

    // Short name used in warning messages, e.g. "Apple iPhone 11 - Screen (Original)"
    public String describe() {
        return brand + " " + model + " - " + fault + " (" + quality + ")";
    }

    public String toString() {
        return quality + " | PKR " + price + " | Stock " + stock;
    }
}
