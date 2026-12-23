package core;

public class T04_StringHandling {
    public static void main (String[] args) {
        //s2 object will shared the memory location of s1 as contents are same. But if we create objects with
        // new then two objects will get created.
        String s1="Ashwani";
        String s2="Ashwani";

        String name="Ashwani Kumar Sharma";
        String [] splitName=name.split(" ");
        System.out.println("First element "+splitName[0]);
        System.out.println("First element "+splitName[1]);
        System.out.println("First element "+splitName[2]);
        System.out.println("************************************************");
        //print character by character of a name variable string
        for (int i=0; i<name.length(); i++) {
            System.out.println(name.charAt(i));
        }
        System.out.println("************************************************");
    }
}
