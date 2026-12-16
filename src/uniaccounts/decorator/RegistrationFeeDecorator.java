package uniaccounts.decorator;

import uniaccounts.model.StudentAccount;
import uniaccounts.strategy.FeeStrategy;

// Decorator Design Pattern: adds a fixed registration fee
public class RegistrationFeeDecorator extends FeeDecorator {

    private final double amount;

    public RegistrationFeeDecorator(FeeStrategy wrapped, double amount) {
        super(wrapped);
        this.amount = amount;
    }

    @Override
    public double calculate(StudentAccount account) {
        return super.calculate(account) + amount;
    }

    @Override
    public String describe() {
        return super.describe() + " + Registration(" + (long) amount + ")";
    }
}
