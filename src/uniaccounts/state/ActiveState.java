package uniaccounts.state;

// State Design Pattern: normal working account
class ActiveState extends BaseAccountState {

    @Override
    public String getName() { return "ACTIVE"; }

    @Override
    public boolean canEnroll() { return true; }

    @Override
    public void suspend(AccountLifecycle account) {
        account.changeState(new SuspendedState());
    }

    @Override
    public void graduate(AccountLifecycle account) {
        account.changeState(new GraduatedState());
    }
}
