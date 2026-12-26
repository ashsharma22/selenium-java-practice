package testNgtest;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;

/**
 * DataProvider with two HashMaps.
 *
 * <p>Each HashMap is one set of data, so the test runs two times.</p>
 *
 * <p>Key line : return new Object[][] { {map1}, {map2} };</p>
 * <p>Remember : "One map = one row = one test run"</p>
 */
public class DataProviderHashMapTest {

    /**
     * Gives two rows of data. Each row has one HashMap.
     *
     * @return two rows, one HashMap in each
     */
    @DataProvider(name = "orderData")
    public Object[][] getData() {
        HashMap<String, String> map1 = new HashMap<>();
        map1.put("email", "user1@test.com");
        map1.put("password", "pass1");
        map1.put("product", "ZARA COAT 3");

        HashMap<String, String> map2 = new HashMap<>();
        map2.put("email", "user2@test.com");
        map2.put("password", "pass2");
        map2.put("product", "ADIDAS ORIGINAL");

        return new Object[][] { {map1}, {map2} };       // ★ KEY LOGIC – 2 rows, 1 map in each
    }

    /**
     * Runs once for each HashMap and reads the values by key.
     *
     * @param input one set of data from the DataProvider
     */
    @Test(dataProvider = "orderData")
    public void submitOrder(HashMap<String, String> input) {
        System.out.println("Email    : " + input.get("email"));
        System.out.println("Password : " + input.get("password"));
        System.out.println("Product  : " + input.get("product"));
        System.out.println("-----");

        Assert.assertNotNull(input.get("product"), "Key 'product' is missing in the map");
    }
}
