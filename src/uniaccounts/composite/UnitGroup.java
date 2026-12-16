package uniaccounts.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.ToDoubleFunction;
import uniaccounts.model.StudentAccount;

// Composite Design Pattern: the Composite (University, Faculty, Department...)
// It holds other units and forwards every operation to them.
public class UnitGroup implements UniversityUnit {

    private final String name;
    private final List<UniversityUnit> children = new ArrayList<>();

    public UnitGroup(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name is required");
        this.name = name;
    }

    public UnitGroup add(UniversityUnit unit) {
        if (unit == this)
            throw new IllegalArgumentException("A group cannot contain itself");
        children.add(unit);
        return this;
    }

    public void remove(UniversityUnit unit) {
        children.remove(unit);
    }

    public List<UniversityUnit> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getStudentCount() {
        int total = 0;
        for (UniversityUnit child : children) {
            total += child.getStudentCount();
        }
        return total;
    }

    @Override
    public double getTotalFees(ToDoubleFunction<StudentAccount> feeFunction) {
        double total = 0;
        for (UniversityUnit child : children) {
            total += child.getTotalFees(feeFunction);
        }
        return total;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + "+ " + name
                + " (" + getStudentCount() + " students)");
        for (UniversityUnit child : children) {
            child.print(indent + "    ");
        }
    }
}
