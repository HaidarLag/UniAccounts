package uniaccounts.decorator;

import uniaccounts.model.StudentAccount;
import uniaccounts.strategy.FeeStrategy;

// Decorator Design Pattern: adds a penalty (percent) for late payment
public class LateFeeDecorator extends FeeDecorator {

    private final double percent;

    public LateFeeDecorator(FeeStrategy wrapped, double percent) {
        super(wrapped);
        this.percent = percent;
    }

    @Override
    public double calculate(StudentAccount account) {
        double amount = super.calculate(account);
        return amount + amount * percent / 100.0;
    }

    @Override
    public String describe() {
        return super.describe() + " + Late(" + (long) percent + "%)";
    }
}
