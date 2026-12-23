package core;

import org.testng.annotations.Test;

public class T02_1_StringTruncatePractice {
    String msg="Please use temporary password 'rahulshettyacademy' to Login.";
    String[] msgArray;
    @Test
    public String stringTruncate() {
        msgArray=msg.split("'");
        return msgArray[1];
    }
}
