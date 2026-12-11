package storage;

import java.util.ArrayList;
import java.util.List;

// Generic class: T is the type of object that was read from the file
// (for example Customer). It also counts the lines that were skipped.
public class ImportResult<T> {
    private final List<T> items = new ArrayList<>();
    private int skipped;

    public void add(T item) { items.add(item); }
    public void skip() { skipped++; }
    public List<T> getItems() { return items; }
    public int getSkipped() { return skipped; }
}
