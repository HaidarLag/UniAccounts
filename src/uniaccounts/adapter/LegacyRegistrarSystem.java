package uniaccounts.adapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Adapter Design Pattern: the Adaptee.
// An old external system we cannot modify. It only understands text lines
// like:  ID;NAME IN CAPITALS;YEAR(1-5);EMAIL;Y|N
public class LegacyRegistrarSystem {

    private final List<String> records = new ArrayList<>();

    public void insertRecord(String line) {
        records.add(line);
    }

    public List<String> getRecords() {
        return Collections.unmodifiableList(records);
    }
}
