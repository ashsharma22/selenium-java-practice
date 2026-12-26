package testNgtest;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

public class Test1 {

    @Parameters ({"URL"})
    @Test
    public void test1(String url) {
        System.out.println("Test 1 - URL: "+url);
    }

    @Test (dataProvider = "getData")
    public void login(String username, String password) {
        System.out.println("username = " + username);
        System.out.println("passowrd = " + password);
    }

    @DataProvider
    public Object[][] getData() {
        Object[][] data = new Object[3][2];

        // 1st Data set
        data[0][0] = "firstusername";
        data[0][1] = "password";

        // 2nd Data set
        data[1][0] = "second-username";
        data[1][1] = "second-password";

        // 3rd Data set
        data[2][0] = "third-username";
        data[2][1] = "third-password";

        return data;
    }
}
