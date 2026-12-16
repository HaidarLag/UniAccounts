package uniaccounts.observer;

// Observer Design Pattern: the Observer contract
public interface AccountObserver {
    void update(AccountEvent event);
}
