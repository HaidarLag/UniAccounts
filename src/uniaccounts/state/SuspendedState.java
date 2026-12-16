package uniaccounts.state;

// State Design Pattern: blocked account (can only be re-activated)
class SuspendedState extends BaseAccountState {

    @Override
    public String getName() { return "SUSPENDED"; }

    @Override
    public void activate(AccountLifecycle account) {
        account.changeState(new ActiveState());
    }
}
