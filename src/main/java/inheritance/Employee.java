package inheritance;

/**
 * Parent class (super class) for the inheritance example.
 *
 * Holds what is common to every employee: name, role, work().
 * Used by : TestLead (child), InheritanceSuperDemo (main)
 */
public class Employee {

    protected String name;                                   // protected = child can use it
    protected String role = "Employee";

    public Employee(String name) {
        this.name = name;
        System.out.println("1. Employee constructor");
    }

    public void work() {
        System.out.println(name + " writes test cases");
    }

    public void login() {                                    // child does not override this
        System.out.println(name + " logged in");
    }
}
