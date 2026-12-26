package inheritance;

/**
 * Child class (sub class). Gets name, role, work() and login() from Employee.
 *
 * Shows the 3 uses of super:
 *   1. super(name)   : call the parent constructor
 *   2. super.role    : read the parent variable
 *   3. super.work()  : call the parent method
 */
public class TestLead extends Employee {                     // 🔗 extends = inheritance

    protected String role = "Test Lead";                     // same name as parent, only to show super.role
    private final int teamSize;

    public TestLead(String name, int teamSize) {
        super(name);                                         // ★ KEY LOGIC – parent is built first
        this.teamSize = teamSize;
        System.out.println("2. TestLead constructor");
    }

    public void showRole() {
        System.out.println("this.role  = " + this.role);     // child variable
        System.out.println("super.role = " + super.role);    // parent variable
    }

    @Override
    public void work() {
        super.work();                                        // 🔼 parent work first
        System.out.println(name + " reviews code for " + teamSize + " engineers");
    }
}
