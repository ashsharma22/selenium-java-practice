package core;

import org.testng.annotations.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class T13_StreamsHandling {
    /**
     * Count total strings starting letter A without using Streams
     */
    @Test(priority = 1)
    public void arrayListWithoutStreams() {
        List<String> list = new ArrayList<>();
        list.add("Ashwani");
        list.add("Akaay");
        list.add("Monika");
        list.add("Arth");

        int count = 0;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).startsWith("A")) {
                count++;
            }
        }
        System.out.println("Total names start with A = " + count);
    }

    /**
     * Count total strings starting letter A using Streams
     */
    @Test(priority = 2)
    public void arrayListWithStreams() {
        List<String> list = new ArrayList<>();
        list.add("Ashwani");
        list.add("Akaay");
        list.add("Monika");
        list.add("Arth");

        long count = list.stream().filter(s -> s.startsWith("A")).count();
        System.out.println("Total names start with A = " + count);

        //print all the names where string count is > 4
        list.stream().filter(s -> s.length() > 4).forEach(s -> System.out.println(s));

        //print only 1 result
        list.stream().filter(s -> s.length() > 4).limit(1).forEach(s -> System.out.println("s = " + s));
    }

    /**
     * Create streams without List object
     * Count total strings starting letter A using Streams and use of return in filter
     */
    @Test(priority = 3)
    public void arrayListWithStreams_2() {
        long count = Stream.of("Ashwani", "Arth", "Monika", "Arth")
                .filter(s -> {
                    s.startsWith("M");
                    return true; //we can add more than 1 action
                })
                .count();

        System.out.println("Total names start with A = " + count);
    }

    /**
     * Manupulation of a string to upper case
     * Count total strings starting letter A using Streams and use of return in filter
     */
    @Test(priority = 4)
    public void streamMap() {
        Stream.of("Ashwani", "Arth", "Monika", "Arth").filter(s -> s.endsWith("a"))
                .map(s -> s.toUpperCase())
                .forEach(s -> System.out.println("s = " + s));
    }

    /**
     * Manupulation of a string to upper case
     */
    @Test(priority = 5)
    public void streamMapArrayToList() {
        String[] array = new String[]{"Ashwani", "Monika", "Arth", "Akaay"};
        // String[] array={"Ashwani", "Monika", "Arth", "Akaay"};
        //or the below
//        String[] array=new String[4];
//        array[0]="Ashwani";
//        array[1]="Monika";
//        array[2]="Arth";
//        array[3]="Akaay";

        List<String> names = new ArrayList<>(Arrays.asList(array));
        names.stream().filter(s -> s.startsWith("A"))
                .map(s -> s.toUpperCase()).sorted()
                .forEach(s -> System.out.println("Names: " + s));

        //List<String> names2=List.of("Visha", "Gayatri", "Jiya", "Rampal", "Usha"); //Immutable cannot be changed
        List<String> names2 = new ArrayList<>(List.of("Vishal", "Gayatri", "Jiya", "Rampal", "Usha")); //mutable

        //Concatenate both list and then print
        Stream.concat(names.stream(), names2.stream()).sorted().forEach(s -> System.out.println("Merged List = " + s));

        //Validate if expected String is in the list
        boolean result = names.stream().anyMatch(s -> s.equalsIgnoreCase("Akaay"));
        System.out.println("String Found = " + result);
    }

    /**
     * Convert stream result to list
     * conver
     */
    @Test(priority = 6)
    public void streamCollect() {
        List<String> list = Stream.of("Ashwani", "Arth", "Monika", "Arth")
                .filter(s -> s.startsWith("A"))
                .map(s -> s.toUpperCase()).collect(Collectors.toList());
        for (String string : list) {
            System.out.println("string = " + string);
        }
    }

    /**
     * Find out distinct values in the list
     */
    @Test(priority = 7)
    public void uniqueValues() {
        List<Integer> numbers = new ArrayList<>(List.of(6, 1, 2, 1, 3, 1, 2, 4, 2, 1, 2, 3, 4, 3));
        //numbers.stream().sorted().collect(Collectors.toSet()).forEach(s -> System.out.println("s = " + s));
        numbers.stream().distinct().sorted().forEach(s -> System.out.println("s = " + s));

        //Give me 2nd value from this
        Set<Integer> set=numbers.stream().distinct().sorted().collect(Collectors.toSet());
        Iterator itr=set.iterator();
        System.out.println("itr.next() = " + itr.next());
        System.out.println("itr.next() = " + itr.next());
    }   
}

