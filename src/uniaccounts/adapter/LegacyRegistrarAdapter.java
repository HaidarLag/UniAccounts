package uniaccounts.adapter;

import java.util.List;
import uniaccounts.model.StudentAccount;

// Adapter Design Pattern: the Adapter.
// Translates our StudentAccount into the legacy text format.
public class LegacyRegistrarAdapter implements RegistrarGateway {

    private static final List<String> LEVELS =
            List.of("L1", "L2", "L3", "M1", "M2");

    private final LegacyRegistrarSystem legacy;

    public LegacyRegistrarAdapter(LegacyRegistrarSystem legacy) {
        if (legacy == null)
            throw new IllegalArgumentException("Legacy system is required");
        this.legacy = legacy;
    }

    @Override
    public void export(StudentAccount account) {
        int year = LEVELS.indexOf(account.getLevel()) + 1;

        String line = String.join(";",
                account.getId(),
                account.getFullName().toUpperCase(),
                String.valueOf(year),
                account.getEmail().toLowerCase(),
                account.hasScholarship() ? "Y" : "N");

        legacy.insertRecord(line);
    }
}
