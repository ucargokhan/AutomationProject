package com.octet.automation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration reader.
 * Reads src/test/resources/config/config.properties
 */
public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties = new Properties();

    private ConfigReader() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("config/config.properties")) {
            if (is == null) {
                throw new RuntimeException("config/config.properties not found on classpath");
            }
            properties.load(is);
            log.info("config.properties loaded successfully");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    public String get(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            log.warn("Property '{}' not found in config", key);
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Cannot parse '{}' as int for key '{}', using default {}", value, key, defaultValue);
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value != null ? Boolean.parseBoolean(value.trim()) : defaultValue;
    }

    // Shortcut getters
    public String getAppUrl()      { return get("app.url"); }
    public String getUsername()    { return get("app.username"); }
    public String getPassword()    { return get("app.password"); }
    public String getSmsCode()     { return get("app.sms.code"); }
    public String getBrowser()     { return get("browser", "chrome"); }
    public boolean isHeadless()    { return getBoolean("headless", false); }
    public int getImplicitWait()   { return getInt("implicit.wait", 10); }
    public int getExplicitWait()   { return getInt("explicit.wait", 20); }
    public String getLocatorFile() { return get("locator.file", "locators/locators.json"); }
}
