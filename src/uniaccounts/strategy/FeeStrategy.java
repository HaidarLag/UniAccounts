package uniaccounts.strategy;

import uniaccounts.model.StudentAccount;

// Strategy Design Pattern: the Strategy contract
// (also the component that the Decorator pattern wraps)
public interface FeeStrategy {

    // Amount in DZD
    double calculate(StudentAccount account);

    String describe();
}
