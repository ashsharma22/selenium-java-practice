package core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class T03_ArrayList {
    public static void main (String[] args) {
        List<String> list=new ArrayList<String>();
        list.add("Sumit");
        list.add("Rahul");
        list.add("Manish");

        for(int i=0; i<list.size(); i++) {
            System.out.println(list.get(i));
        }
        System.out.println("Advanced For Loop: ");
        for(String s: list) {
            System.out.println(s);
        }
        //Convert to Array list and check if BMW is present in the list
        String[] cars1 = new String[] {"Volvo", "BMW", "Ford", "Mazda"};
        List<String> carList= Arrays.asList(cars1);
        if(carList.contains("BMW")) {
            System.out.println("BMW is present in the list");
        } else
            System.out.println("BMW is NOT present in the list");
    }
}
