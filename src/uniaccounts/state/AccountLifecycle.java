package uniaccounts.state;

import uniaccounts.model.StudentAccount;
import uniaccounts.observer.AccountEvent;
import uniaccounts.observer.EventPublisher;

// State Design Pattern: the Context.
// StudentAccount is immutable (Builder), so its status lives here.
public class AccountLifecycle {

    private final StudentAccount account;
    private final EventPublisher events;
    private AccountState state = new PendingState();

    public AccountLifecycle(StudentAccount account, EventPublisher events) {
        this.account = account;
        this.events = events;
    }

    // The context only delegates; the state object decides what happens
    public void activate() { state.activate(this); }
    public void suspend()  { state.suspend(this); }
    public void graduate() { state.graduate(this); }

    public boolean canEnroll() { return state.canEnroll(); }

    public String getStateName() { return state.getName(); }

    public StudentAccount getAccount() { return account; }

    // Called by the states only (package-private)
    void changeState(AccountState next) {
        String previous = state.getName();
        state = next;

        // Observer Design Pattern: tell everybody who is listening
        events.publish(new AccountEvent(
                AccountEvent.Type.STATE_CHANGED,
                account,
                "Student " + account.getId() + ": "
                        + previous + " -> " + next.getName()));
    }
}
