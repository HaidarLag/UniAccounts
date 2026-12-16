package uniaccounts.state;

// State Design Pattern: final state, no more transitions
class GraduatedState extends BaseAccountState {

    @Override
    public String getName() { return "GRADUATED"; }
}
