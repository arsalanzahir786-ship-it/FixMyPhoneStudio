package finance;

import repair.RepairShop;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Revenue record: adds up the money received for every day, month or year.
// It reads the permanent payment ledger, so deleted orders are still counted.
public class RevenueReport {

    // Enum: the three ways of grouping the revenue
    public enum Period {
        DAILY("Daily"),
        MONTHLY("Monthly"),
        YEARLY("Yearly");

        private final String label;

        Period(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Period period;
    private final Map<String, Double> amounts = new TreeMap<>();
    private final Map<String, Integer> counts = new TreeMap<>();
    private final Map<String, Double> periodMethodAmounts = new TreeMap<>();   // "period|method" -> amount
    private final Map<String, Double> methodAmounts = new TreeMap<>();         // method -> amount (all time)
    private final Map<String, Integer> methodCounts = new TreeMap<>();         // method -> payments (all time)

    public RevenueReport(RepairShop shop, Period period) {
        this.period = period;
        for (LedgerEntry entry : shop.getLedger()) {
            String key = keyFor(entry.getDate());
            String method = entry.getMethodName();
            addTo(amounts, key, entry.getAmount());
            addCount(counts, key);
            addTo(periodMethodAmounts, key + "|" + method, entry.getAmount());
            addTo(methodAmounts, method, entry.getAmount());
            addCount(methodCounts, method);
        }
    }

    private void addTo(Map<String, Double> map, String key, double value) {
        double old = 0;
        if (map.containsKey(key)) {
            old = map.get(key);
        }
        map.put(key, old + value);
    }

    private void addCount(Map<String, Integer> map, String key) {
        int old = 0;
        if (map.containsKey(key)) {
            old = map.get(key);
        }
        map.put(key, old + 1);
    }

    // Daily = 2026-12-10, Monthly = 2026-12, Yearly = 2026
    public String keyFor(LocalDate date) {
        String text = date.toString();
        if (period == Period.MONTHLY) {
            return text.substring(0, 7);
        }
        if (period == Period.YEARLY) {
            return text.substring(0, 4);
        }
        return text;
    }

    // All periods that have revenue, newest first
    public List<String> periods() {
        List<String> list = new ArrayList<>(amounts.keySet());
        Collections.reverse(list);
        return list;
    }

    public double revenueFor(String key) {
        if (amounts.containsKey(key)) {
            return amounts.get(key);
        }
        return 0;
    }

    public int jobsFor(String key) {
        if (counts.containsKey(key)) {
            return counts.get(key);
        }
        return 0;
    }

    // Revenue of one period received with one payment method (Cash, Card, Online)
    public double revenueFor(String key, String method) {
        String composite = key + "|" + method;
        if (periodMethodAmounts.containsKey(composite)) {
            return periodMethodAmounts.get(composite);
        }
        return 0;
    }

    // All-time totals for one payment method
    public double methodTotal(String method) {
        if (methodAmounts.containsKey(method)) {
            return methodAmounts.get(method);
        }
        return 0;
    }

    public int methodCount(String method) {
        if (methodCounts.containsKey(method)) {
            return methodCounts.get(method);
        }
        return 0;
    }

    public double total() {
        double sum = 0;
        for (double value : amounts.values()) {
            sum = sum + value;
        }
        return sum;
    }

    public Period getPeriod() {
        return period;
    }
}
