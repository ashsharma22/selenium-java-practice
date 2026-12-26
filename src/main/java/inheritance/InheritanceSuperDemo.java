package inheritance;

/**
 * Inheritance with the super keyword
 *
 * Scenario : Reuse common code from a parent class and add extra code in the child
 * Classes  : Employee (parent) -> TestLead (child)
 * Approach : Child extends parent; super reaches the parent constructor, variable and method.
 * Key line : super(name);
 * Remember : "this = my own, super = my parent's"
 */
public class InheritanceSuperDemo {

    public static void main(String[] args) {
        System.out.println("--- Create object ---");
        TestLead lead = new TestLead("Ravi", 5);             // parent constructor runs first

        System.out.println("--- Inherited method ---");
        lead.login();                                        // written only in Employee

        System.out.println("--- super.variable ---");
        lead.showRole();

        System.out.println("--- super.method() ---");
        lead.work();                                         // parent line, then child line
    }
}
