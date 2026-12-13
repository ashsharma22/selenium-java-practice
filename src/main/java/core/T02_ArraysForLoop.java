package core;

public class T02_ArraysForLoop {
    public static void main(String[] args) {
        int[] arr={5,10,15,20,25};
        int arrLength=arr.length;
        System.out.println("Integer Array Length "+arrLength);

        for(int i=0; i<arrLength; i++) {
            System.out.println("Integer Array Print "+arr[i]);
        }

        //First way to create an Array - Most common
        String[] stringArray={"Sumit", "Manish", "Rahul"};
        for(String str: stringArray) {
            System.out.println(str);
        }

        //Second way to create an Array
        String[] cars = new String[4]; // size is 4

        cars[0] = "Volvo";
        cars[1] = "BMW";
        cars[2] = "Ford";
        cars[3] = "Mazda";
    }
    }


