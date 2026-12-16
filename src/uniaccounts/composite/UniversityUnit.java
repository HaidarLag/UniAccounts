package uniaccounts.composite;

import java.util.function.ToDoubleFunction;
import uniaccounts.model.StudentAccount;

// Composite Design Pattern: the Component.
// A single student and a whole faculty are used through the same interface.
public interface UniversityUnit {

    String getName();

    int getStudentCount();

    double getTotalFees(ToDoubleFunction<StudentAccount> feeFunction);

    void print(String indent);
}
