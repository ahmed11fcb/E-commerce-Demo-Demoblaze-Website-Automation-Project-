package utils;

import java.io.FileInputStream;
import java.util.Properties;

public class ConfigReader {
    private static ConfigReader instance;
    private final Properties prop;

    private ConfigReader()
    {
        prop=new Properties();
        try (FileInputStream inputStream=new FileInputStream("src/main/resources/testing.properties"))
        {
            prop.load(inputStream);
        }catch (Exception e)
        {
            System.out.println(e.getMessage());
        }
        // Allow overriding any key from the command line, e.g. mvn test -Dheadless=true -Dbrowser=firefox
        for (String key : prop.stringPropertyNames())
        {
            String override = System.getProperty(key);
            if (override != null && !override.isBlank())
            {
                prop.setProperty(key, override);
            }
        }
    }

    public static synchronized ConfigReader getInstance()
    {
        if (instance == null )
        {
            instance=new ConfigReader();
        }
        return instance;
    }

    public Properties intiProp()
    {
        return prop;
    }
}
