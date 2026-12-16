package uniaccounts.facade;

import uniaccounts.adapter.LegacyRegistrarAdapter;
import uniaccounts.adapter.LegacyRegistrarSystem;
import uniaccounts.adapter.RegistrarGateway;
import uniaccounts.composite.UniversityUnit;
import uniaccounts.decorator.LateFeeDecorator;
import uniaccounts.decorator.RegistrationFeeDecorator;
import uniaccounts.model.StudentAccount;
import uniaccounts.observer.EmailNotificationObserver;
import uniaccounts.repository.StudentRepository;
import uniaccounts.state.AccountLifecycle;
import uniaccounts.strategy.FeeStrategy;
import uniaccounts.strategy.ScholarshipFeeStrategy;
import uniaccounts.strategy.StandardFeeStrategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Facade Design Pattern.
// One simple entry point that hides the repository, the lifecycle (State),
// the observers, the fee rules (Strategy + Decorator) and the legacy
// registrar (Adapter). The caller never touches those classes directly.
public class UniAccountsFacade {

    private static final double REGISTRATION_FEE = 2000;
    private static final double LATE_PERCENT = 5;

    private final StudentRepository repository =
            StudentRepository.getInstance();

    private final Map<String, AccountLifecycle> lifecycles = new HashMap<>();

    private final EmailNotificationObserver emailObserver =
            new EmailNotificationObserver();

    private final LegacyRegistrarSystem legacySystem =
            new LegacyRegistrarSystem();

    private final RegistrarGateway registrar =
            new LegacyRegistrarAdapter(legacySystem);

    public UniAccountsFacade() {
        repository.events().attach(emailObserver);
    }

    // ---- Accounts -------------------------------------------------------

    public StudentAccount register(String id, String fullName, String email,
                                   String level, String major,
                                   boolean scholarship, List<String> courses) {

        StudentAccount account = new StudentAccount.Builder(id, fullName, email)
                .level(level)
                .major(major)
                .scholarship(scholarship)
                .courses(courses)
                .build();

        repository.add(account);
        lifecycles.put(account.getId(),
                new AccountLifecycle(account, repository.events()));
        return account;
    }

    public StudentAccount find(String id) {
        return repository.findById(id);
    }

    // ---- Lifecycle (State) ---------------------------------------------

    public void activate(String id)  { lifecycleOf(id).activate(); }
    public void suspend(String id)   { lifecycleOf(id).suspend(); }
    public void graduate(String id)  { lifecycleOf(id).graduate(); }

    public String statusOf(String id) {
        return lifecycleOf(id).getStateName();
    }

    public boolean canEnroll(String id) {
        return lifecycleOf(id).canEnroll();
    }

    // ---- Fees (Strategy + Decorator) -----------------------------------

    public double calculateFee(String id, boolean paidLate) {
        StudentAccount account = requireAccount(id);
        return buildFeeStrategy(account, paidLate).calculate(account);
    }

    public String describeFee(String id, boolean paidLate) {
        return buildFeeStrategy(requireAccount(id), paidLate).describe();
    }

    // Used by the Composite: fee of any student, whatever the unit
    public double feeOf(StudentAccount account) {
        return buildFeeStrategy(account, false).calculate(account);
    }

    public double totalFees(UniversityUnit unit) {
        return unit.getTotalFees(this::feeOf);
    }

    // ---- Legacy registrar (Adapter) ------------------------------------

    public void exportToRegistrar(String id) {
        registrar.export(requireAccount(id));
    }

    public void exportAllToRegistrar() {
        for (StudentAccount account : repository.findAll()) {
            registrar.export(account);
        }
    }

    public List<String> registrarRecords() {
        return legacySystem.getRecords();
    }

    public int emailsSent() {
        return emailObserver.getSentCount();
    }

    // ---- Internals -----------------------------------------------------

    private FeeStrategy buildFeeStrategy(StudentAccount account,
                                         boolean paidLate) {
        // Strategy: choose the algorithm
        FeeStrategy base = account.hasScholarship()
                ? new ScholarshipFeeStrategy()
                : new StandardFeeStrategy();

        // Decorator: stack extra rules on top of the chosen strategy
        FeeStrategy result =
                new RegistrationFeeDecorator(base, REGISTRATION_FEE);

        if (paidLate) {
            result = new LateFeeDecorator(result, LATE_PERCENT);
        }
        return result;
    }

    private AccountLifecycle lifecycleOf(String id) {
        AccountLifecycle lifecycle = lifecycles.get(id);

        if (lifecycle == null) {
            // Account added directly to the repository (before the facade)
            lifecycle = new AccountLifecycle(
                    requireAccount(id), repository.events());
            lifecycles.put(id, lifecycle);
        }
        return lifecycle;
    }

    private StudentAccount requireAccount(String id) {
        StudentAccount account = repository.findById(id);
        if (account == null)
            throw new IllegalArgumentException("Unknown student: " + id);
        return account;
    }
}
