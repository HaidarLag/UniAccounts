package uniaccounts.strategy;

import uniaccounts.model.StudentAccount;

// Strategy Design Pattern: students with a scholarship pay nothing
public class ScholarshipFeeStrategy implements FeeStrategy {

    @Override
    public double calculate(StudentAccount account) {
        return 0;
    }

    @Override
    public String describe() { return "Scholarship"; }
}
