package uniaccounts.decorator;

import uniaccounts.model.StudentAccount;
import uniaccounts.strategy.FeeStrategy;

// Decorator Design Pattern: base decorator.
// It IS a FeeStrategy and it HAS a FeeStrategy.
public abstract class FeeDecorator implements FeeStrategy {

    protected final FeeStrategy wrapped;

    protected FeeDecorator(FeeStrategy wrapped) {
        if (wrapped == null)
            throw new IllegalArgumentException("Wrapped strategy is required");
        this.wrapped = wrapped;
    }

    @Override
    public double calculate(StudentAccount account) {
        return wrapped.calculate(account);
    }

    @Override
    public String describe() {
        return wrapped.describe();
    }
}
