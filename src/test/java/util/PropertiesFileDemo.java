package util;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesFileDemo {

    @Test
    public void propTest() throws IOException {
        Properties prop=new Properties();

        InputStream in=PropertiesFileDemo.class.getClassLoader().getResourceAsStream("config.properties");
        prop.load(in);
        Assert.assertEquals(prop.getProperty("browser"), "chrome");

    }
}
