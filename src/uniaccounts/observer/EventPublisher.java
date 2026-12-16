package uniaccounts.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Observer Design Pattern: the Subject (keeps the list of observers)
public class EventPublisher {

    private final List<AccountObserver> observers =
            new CopyOnWriteArrayList<>();

    public void attach(AccountObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(AccountObserver observer) {
        observers.remove(observer);
    }

    public void publish(AccountEvent event) {
        for (AccountObserver observer : observers) {
            observer.update(event);
        }
    }

    public int observerCount() {
        return observers.size();
    }
}
