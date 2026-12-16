package uniaccounts.state;

// State Design Pattern: new account waiting for activation
class PendingState extends BaseAccountState {

    @Override
    public String getName() { return "PENDING"; }

    @Override
    public void activate(AccountLifecycle account) {
        account.changeState(new ActiveState());
    }
}
