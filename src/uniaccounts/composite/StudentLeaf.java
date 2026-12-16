package uniaccounts.composite;

import java.util.function.ToDoubleFunction;
import uniaccounts.model.StudentAccount;

// Composite Design Pattern: the Leaf (has no children)
public class StudentLeaf implements UniversityUnit {

    private final StudentAccount account;

    public StudentLeaf(StudentAccount account) {
        if (account == null)
            throw new IllegalArgumentException("Account is required");
        this.account = account;
    }

    @Override
    public String getName() { return account.getFullName(); }

    @Override
    public int getStudentCount() { return 1; }

    @Override
    public double getTotalFees(ToDoubleFunction<StudentAccount> feeFunction) {
        return feeFunction.applyAsDouble(account);
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "- " + account.getFullName()
                + " [" + account.getId() + ", " + account.getLevel() + "]");
    }
}
