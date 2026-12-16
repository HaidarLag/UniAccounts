package uniaccounts.state;

// Default behaviour: every transition is illegal.
// Concrete states override only the transitions they allow.
abstract class BaseAccountState implements AccountState {

    @Override
    public boolean canEnroll() {
        return false;
    }

    @Override
    public void activate(AccountLifecycle account) {
        reject("activate");
    }

    @Override
    public void suspend(AccountLifecycle account) {
        reject("suspend");
    }

    @Override
    public void graduate(AccountLifecycle account) {
        reject("graduate");
    }

    private void reject(String action) {
        throw new IllegalStateException(
                "Cannot " + action + " an account in state " + getName());
    }
}
