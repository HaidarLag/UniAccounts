package uniaccounts.observer;

import uniaccounts.model.StudentAccount;

// The data sent from the Subject to every Observer
public class AccountEvent {

    public enum Type { ADDED, STATE_CHANGED }

    private final Type type;
    private final StudentAccount account;
    private final String message;

    public AccountEvent(Type type, StudentAccount account, String message) {
        this.type = type;
        this.account = account;
        this.message = message;
    }

    public Type getType() { return type; }
    public StudentAccount getAccount() { return account; }
    public String getMessage() { return message; }
}
