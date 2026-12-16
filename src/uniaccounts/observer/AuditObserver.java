package uniaccounts.observer;

import uniaccounts.audit.AuditLogger;

// Observer Design Pattern: records every event in the audit log
public class AuditObserver implements AccountObserver {

    @Override
    public void update(AccountEvent event) {
        AuditLogger.getInstance().log(event.getMessage());
    }
}
