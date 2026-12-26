package testNgtest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;

/**
 * DataProvider that reads its data from a JSON file.
 *
 * <p>File : src/test/resources/orderData.json</p>
 * <p>Flow : JSON file → List of HashMaps → Object[][] → test</p>
 * <p>Remember : "One { } in JSON = one map = one test run"</p>
 */
public class DataProviderJsonTest {

    /**
     * Reads a JSON file from the resources folder.
     *
     * @param fileName file name with extension, for example orderData.json
     * @return one HashMap for each { } block in the file
     * @throws IOException if the JSON is not valid
     */
    private List<HashMap<String, String>> readJson(String fileName) throws IOException {
        try (InputStream file = getClass().getClassLoader().getResourceAsStream(fileName)) {
            Assert.assertNotNull(file, fileName + " not found in src/test/resources");

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(file, new TypeReference<>() { });   // ★ KEY LOGIC – JSON to List of maps
        }
    }

    /**
     * Puts each HashMap in its own row.
     *
     * @return one row for each { } block in the JSON file
     * @throws IOException if the file cannot be read
     */
    @DataProvider(name = "orderData")
    public Object[][] getData() throws IOException {
        List<HashMap<String, String>> list = readJson("orderData.json");

        Object[][] data = new Object[list.size()][1];       // rows = maps, 1 column
        for (int i = 0; i < list.size(); i++) {
            data[i][0] = list.get(i);
        }
        return data;
    }

    /**
     * Runs once for each { } block in the JSON file.
     *
     * @param input one set of data from the JSON file
     */
    @Test(dataProvider = "orderData")
    public void submitOrder(HashMap<String, String> input) {
        System.out.println("Email    : " + input.get("email"));
        System.out.println("Password : " + input.get("password"));
        System.out.println("Product  : " + input.get("product"));
        System.out.println("-----");

        Assert.assertNotNull(input.get("product"), "Key 'product' is missing in the JSON");
    }
}