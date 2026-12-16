package uniaccounts.observer;

// Observer Design Pattern: "sends" an email when an account changes state
// (simulated with a console message)
public class EmailNotificationObserver implements AccountObserver {

    private int sent = 0;

    @Override
    public void update(AccountEvent event) {
        if (event.getType() != AccountEvent.Type.STATE_CHANGED) {
            return;
        }

        sent++;
        System.out.println("[EMAIL] To: " + event.getAccount().getEmail()
                + " | " + event.getMessage());
    }

    public int getSentCount() { return sent; }
}
