package uniaccounts.decorator;

import uniaccounts.model.StudentAccount;
import uniaccounts.strategy.FeeStrategy;

// Decorator Design Pattern: subtracts a discount (percent)
public class DiscountDecorator extends FeeDecorator {

    private final double percent;

    public DiscountDecorator(FeeStrategy wrapped, double percent) {
        super(wrapped);
        if (percent < 0 || percent > 100)
            throw new IllegalArgumentException("Percent must be 0..100");
        this.percent = percent;
    }

    @Override
    public double calculate(StudentAccount account) {
        double amount = super.calculate(account);
        return amount - amount * percent / 100.0;
    }

    @Override
    public String describe() {
        return super.describe() + " - Discount(" + (long) percent + "%)";
    }
}
