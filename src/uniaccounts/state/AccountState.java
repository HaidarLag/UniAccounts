package uniaccounts.state;

// State Design Pattern: the State contract.
// Every state decides which transitions are allowed.
public interface AccountState {

    String getName();

    boolean canEnroll();

    void activate(AccountLifecycle account);

    void suspend(AccountLifecycle account);

    void graduate(AccountLifecycle account);
}
