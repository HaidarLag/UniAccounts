package uniaccounts.adapter;

import uniaccounts.model.StudentAccount;

// Adapter Design Pattern: the Target interface our system wants to use
public interface RegistrarGateway {
    void export(StudentAccount account);
}
