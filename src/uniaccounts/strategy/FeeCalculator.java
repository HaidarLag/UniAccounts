package uniaccounts.strategy;

import uniaccounts.model.StudentAccount;

// Strategy Design Pattern: the Context.
// The algorithm can be swapped at runtime with setStrategy().
public class FeeCalculator {

    private FeeStrategy strategy;

    public FeeCalculator(FeeStrategy strategy) {
        if (strategy == null)
            throw new IllegalArgumentException("Strategy cannot be null");
        this.strategy = strategy;
    }

    public void setStrategy(FeeStrategy strategy) {
        if (strategy == null)
            throw new IllegalArgumentException("Strategy cannot be null");
        this.strategy = strategy;
    }

    public FeeStrategy getStrategy() { return strategy; }

    public double calculate(StudentAccount account) {
        return strategy.calculate(account);
    }
}
