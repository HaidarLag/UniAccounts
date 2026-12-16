package uniaccounts.app;

import uniaccounts.model.StudentAccount;
import uniaccounts.repository.StudentRepository;
import uniaccounts.audit.AuditLogger;
import uniaccounts.prototype.StudentAccountPrototype;

import uniaccounts.adapter.LegacyRegistrarAdapter;
import uniaccounts.adapter.LegacyRegistrarSystem;
import uniaccounts.composite.StudentLeaf;
import uniaccounts.composite.UnitGroup;
import uniaccounts.decorator.DiscountDecorator;
import uniaccounts.decorator.LateFeeDecorator;
import uniaccounts.decorator.RegistrationFeeDecorator;
import uniaccounts.facade.UniAccountsFacade;
import uniaccounts.observer.AccountObserver;
import uniaccounts.strategy.FeeCalculator;
import uniaccounts.strategy.PerCourseFeeStrategy;
import uniaccounts.strategy.ScholarshipFeeStrategy;
import uniaccounts.strategy.StandardFeeStrategy;

import java.util.List;

// Main Class
public class Main {

    public static void main(String[] args) {

        System.out.println("===== UniAccounts System =====");

        // Singleton: Get the unique repository
        StudentRepository repository =
                StudentRepository.getInstance();

        // Create a template account using Builder
        StudentAccount template =
                new StudentAccount.Builder(
                        "TEMPLATE",
                        "Template Student",
                        "template@univ.dz"
                )
                .level("L3")
                .major("Computer Science")
                .courses(List.of("IHM", "GL", "Prop"))
                .build();

        // Prototype: Create accounts from the template
        StudentAccountPrototype prototype =
                new StudentAccountPrototype(template);

        StudentAccount student1 = prototype.create(
                "2026001",
                "ISMAIL LABBI",
                "ismail2006@univ.dz"
        );

        StudentAccount student2 = prototype.create(
                "2026002",
                "HAIDAR",
                "HAIDAR@univ.dz"
        );

        // Builder: Create another customized account
        StudentAccount student3 =
                new StudentAccount.Builder(
                        "2026003",
                        "ALI",
                        "ali@univ.dz"
                )
                .phone("0550000000")
                .level("M2")
                .major("Networks")
                .scholarship(true)
                .courses(List.of(
                        "Network Security",
                        "Linux"
                ))
                .build();

        // Add accounts to repository
        repository.add(student1);
        repository.add(student2);
        repository.add(student3);

        // Display all students
        System.out.println("\n===== Students =====");

        for (StudentAccount student : repository.findAll()) {
            System.out.println(student);
        }

        // Test Singleton
        System.out.println("\n===== Singleton Test =====");

        System.out.println(
                "Same repository? " +
                (repository == StudentRepository.getInstance())
        );

        System.out.println(
                "Same logger? " +
                (AuditLogger.getInstance() ==
                 AuditLogger.getInstance())
        );

        // Test duplicate ID
        System.out.println("\n===== Duplicate ID Test =====");

        try {
            repository.add(
                    new StudentAccount.Builder(
                            "2026001",
                            "Another Student",
                            "another@univ.dz"
                    ).build()
            );

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test invalid email
        System.out.println("\n===== Invalid Email Test =====");

        try {
            new StudentAccount.Builder(
                    "2026004",
                    "Test Student",
                    "invalid-email"
            ).build();

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
// Test Default Values
 System.out.println("\n===== Default Values Test =====");

 StudentAccount defaultStudent =
        new StudentAccount.Builder(
                "2026005",
                "Default Student",
                "default@univ.dz"
        ).build();

 System.out.println("Phone: " + defaultStudent.getPhone());
 System.out.println("Level: " + defaultStudent.getLevel());
 System.out.println("Major: " + defaultStudent.getMajor());
 System.out.println("Scholarship: " +
        defaultStudent.hasScholarship());
 System.out.println("Courses: " +
        defaultStudent.getCourses());
        // Test Invalid Level
 System.out.println("\n===== Invalid Level Test =====");

 try {
    new StudentAccount.Builder(
            "2026006",
            "Invalid Level Student",
            "level@univ.dz"
    ).level("L5").build();

 } catch (IllegalArgumentException e) {
    System.out.println("Error: " + e.getMessage());
 }
 // Test Prototype Copy
 System.out.println("\n===== Prototype Test =====");

 System.out.println("ISMAIL LABBILevel: " +
        student1.getLevel());

 System.out.println("HAIDAR Level: " +
        student2.getLevel());

 System.out.println("ISMAIL LABBI Courses: " +
        student1.getCourses());

 System.out.println("HAIDAR Courses: " +
        student2.getCourses());
        // ================= Part 2 =================
        // Facade: one object hides all the subsystems
        UniAccountsFacade facade = new UniAccountsFacade();

        StudentAccount s10 = facade.register("2026010", "SARA BENALI",
                "sara@univ.dz", "L2", "Computer Science",
                false, List.of("IHM", "GL"));

        StudentAccount s11 = facade.register("2026011", "YACINE",
                "yacine@univ.dz", "M1", "Networks",
                true, List.of("Linux", "Security", "Cloud"));

        // ----- State -----
        System.out.println("\n===== State Test =====");
        System.out.println("Status: " + facade.statusOf("2026010"));
        System.out.println("Can enroll? " + facade.canEnroll("2026010"));

        facade.activate("2026010");
        System.out.println("Can enroll? " + facade.canEnroll("2026010"));

        facade.suspend("2026010");
        System.out.println("Can enroll? " + facade.canEnroll("2026010"));

        try {
            facade.graduate("2026010");   // illegal: suspended -> graduated
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }

        facade.activate("2026010");       // reinstated
        facade.graduate("2026010");

        try {
            facade.activate("2026010");   // graduated is final
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Old accounts (added before the facade) also get a lifecycle
        facade.activate("2026001");

        // ----- Observer -----
        System.out.println("\n===== Observer Test =====");
        System.out.println("Emails sent so far: " + facade.emailsSent());

        // A new observer can be plugged in without changing any other class
        AccountObserver console = event ->
                System.out.println("[CUSTOM OBSERVER] " + event.getType()
                        + " -> " + event.getMessage());

        repository.events().attach(console);
        facade.activate("2026011");
        repository.events().detach(console);
        facade.suspend("2026011");        // custom observer no longer called
        System.out.println("Emails sent so far: " + facade.emailsSent());

        // ----- Strategy -----
        System.out.println("\n===== Strategy Test =====");
        FeeCalculator calculator = new FeeCalculator(new StandardFeeStrategy());
        System.out.println("Standard      : " + calculator.calculate(student3));

        calculator.setStrategy(new ScholarshipFeeStrategy());
        System.out.println("Scholarship   : " + calculator.calculate(student3));

        calculator.setStrategy(new PerCourseFeeStrategy(3000));
        System.out.println("Per course    : " + calculator.calculate(student3));

        // ----- Decorator -----
        System.out.println("\n===== Decorator Test =====");
        FeeCalculator decorated = new FeeCalculator(
                new LateFeeDecorator(
                        new DiscountDecorator(
                                new RegistrationFeeDecorator(
                                        new StandardFeeStrategy(), 2000),
                                10),
                        5));
        System.out.println(decorated.getStrategy().describe());
        System.out.println("Fee: " + decorated.calculate(s10));

        // ----- Composite -----
        System.out.println("\n===== Composite Test =====");
        UnitGroup computerScience = new UnitGroup("Computer Science Dept")
                .add(new StudentLeaf(student1))
                .add(new StudentLeaf(student2))
                .add(new StudentLeaf(s10));

        UnitGroup networks = new UnitGroup("Networks Dept")
                .add(new StudentLeaf(student3))
                .add(new StudentLeaf(s11));

        UnitGroup university = new UnitGroup("University")
                .add(new UnitGroup("Faculty of Sciences")
                        .add(computerScience)
                        .add(networks));

        university.print("");
        System.out.println("Total students: " + university.getStudentCount());
        System.out.println("Total fees (DZD): " + facade.totalFees(university));
        System.out.println("CS Dept fees (DZD): "
                + facade.totalFees(computerScience));

        // ----- Adapter -----
        System.out.println("\n===== Adapter Test =====");
        LegacyRegistrarSystem legacy = new LegacyRegistrarSystem();
        new LegacyRegistrarAdapter(legacy).export(student3);
        System.out.println("Legacy record: " + legacy.getRecords().get(0));

        // ----- Facade -----
        System.out.println("\n===== Facade Test =====");
        System.out.println("Fee 2026001 on time: "
                + facade.calculateFee("2026001", false)
                + "  (" + facade.describeFee("2026001", false) + ")");
        System.out.println("Fee 2026001 late   : "
                + facade.calculateFee("2026001", true)
                + "  (" + facade.describeFee("2026001", true) + ")");
        System.out.println("Fee 2026011 (scholarship): "
                + facade.calculateFee("2026011", false)
                + "  (" + facade.describeFee("2026011", false) + ")");

        facade.exportAllToRegistrar();
        System.out.println("Exported to registrar:");
        for (String record : facade.registrarRecords()) {
            System.out.println("  " + record);
        }

        // Final result
        System.out.println("\n===== Final Result =====");

        System.out.println(
                "Total students: " + repository.size()
        );

        System.out.println(
                "Total audit logs: " +
                AuditLogger.getInstance().getLogs().size()
        );

        System.out.println("\n===== Program Finished =====");
    }
}