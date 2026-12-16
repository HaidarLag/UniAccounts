package uniaccounts.strategy;

import uniaccounts.model.StudentAccount;

// Strategy Design Pattern: pay only for the courses taken
public class PerCourseFeeStrategy implements FeeStrategy {

    private final double pricePerCourse;

    public PerCourseFeeStrategy(double pricePerCourse) {
        if (pricePerCourse < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.pricePerCourse = pricePerCourse;
    }

    @Override
    public double calculate(StudentAccount account) {
        return pricePerCourse * account.getCourses().size();
    }

    @Override
    public String describe() {
        return "PerCourse(" + (long) pricePerCourse + ")";
    }
}
