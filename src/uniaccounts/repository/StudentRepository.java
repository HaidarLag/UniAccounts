package uniaccounts.repository;

import uniaccounts.model.StudentAccount;
import uniaccounts.observer.AccountEvent;
import uniaccounts.observer.AuditObserver;
import uniaccounts.observer.EventPublisher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

// Singleton Design Pattern
// Observer Design Pattern: the repository is also the Subject
public class StudentRepository {

    private static final StudentRepository instance =
            new StudentRepository();

    private final Map<String, StudentAccount> accounts =
            new LinkedHashMap<>();

    private final EventPublisher events = new EventPublisher();

    private StudentRepository() {
        // The audit log is just one observer among others
        events.attach(new AuditObserver());
    }

    public EventPublisher events() {
        return events;
    }

    public static StudentRepository getInstance() {
        return instance;
    }

    public synchronized void add(StudentAccount account) {

        if (accounts.containsKey(account.getId())) {
            throw new IllegalArgumentException(
                    "This ID already exists: " + account.getId()
            );
        }

        accounts.put(account.getId(), account);

        events.publish(new AccountEvent(
                AccountEvent.Type.ADDED,
                account,
                "Student added: " + account.getId()
        ));
    }

    public synchronized StudentAccount findById(String id) {
        return accounts.get(id);
    }

    public synchronized Collection<StudentAccount> findAll() {
        return new ArrayList<>(accounts.values());
    }

    public synchronized int size() {
        return accounts.size();
    }
}