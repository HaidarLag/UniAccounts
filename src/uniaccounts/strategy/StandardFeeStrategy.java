package uniaccounts.strategy;

import uniaccounts.model.StudentAccount;

// Strategy Design Pattern: base fee by level + fee per course
// (sample amounts for the demo)
public class StandardFeeStrategy implements FeeStrategy {

    private static final double COURSE_FEE = 1500;

    @Override
    public double calculate(StudentAccount account) {
        return baseFee(account.getLevel())
                + COURSE_FEE * account.getCourses().size();
    }

    private double baseFee(String level) {
        if (level.startsWith("M")) {
            return 30000;
        }
        return level.equals("L3") ? 22000 : 20000;
    }

    @Override
    public String describe() { return "Standard"; }
}
