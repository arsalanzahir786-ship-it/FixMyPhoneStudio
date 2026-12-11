package finance;

// Enum: the fixed list of ways a customer can pay.
public enum PaymentMethod {
    CASH("Cash", "Cash"),
    CARD("Card", "Card"),
    BANK_TRANSFER("Online (bank transfer)", "Online");

    private final String label;       // shown on the payment window and the receipt
    private final String shortName;   // shown in the reports

    PaymentMethod(String label, String shortName) {
        this.label = label;
        this.shortName = shortName;
    }

    public String getLabel() {
        return label;
    }

    public String getShortName() {
        return shortName;
    }

    // Finds the method from the text saved in a job. Old jobs saved "Bank transfer".
    // Returns null if the text is not a payment method (for example "Not recorded").
    public static PaymentMethod fromLabel(String text) {
        if (text == null) {
            return null;
        }
        String clean = text.trim();
        for (PaymentMethod m : values()) {
            if (m.label.equalsIgnoreCase(clean) || m.shortName.equalsIgnoreCase(clean)) {
                return m;
            }
        }
        if (clean.equalsIgnoreCase("Bank transfer")) {
            return BANK_TRANSFER;
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
