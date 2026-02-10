package org.example.quanlichitieu.config;

import java.io.InputStream;
import java.net.URL;
import java.util.Properties;

public class ConfigManager {
    private static final String CONFIG_FILE_PATH = "/org/example/quanlichitieu/config/config.properties";
    private static final Properties properties = new Properties();

    static {
        try(
                InputStream inputStream = ConfigManager.class.getResourceAsStream(CONFIG_FILE_PATH)
        ){
            properties.load(inputStream);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}
