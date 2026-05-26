package com.bruteforce;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * 設定ファイル読み込みクラス
 */
public class ConfigLoader {

    private static final Logger logger = Logger.getLogger(ConfigLoader.class.getName());
    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties = new Properties();

    static {
        loadConfiguration();
    }

    private static void loadConfiguration() {
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
            logger.info("Configuration loaded from " + CONFIG_FILE);
        } catch (IOException e) {
            logger.warning("Could not load config file, using defaults: " + e.getMessage());
            setDefaults();
        }
    }

    private static void setDefaults() {
        properties.setProperty("target.url", "https://example.com");
        properties.setProperty("input.selector", "#password");
        properties.setProperty("button.selector", "#submit");
        properties.setProperty("thread.count", "4");
        properties.setProperty("batch.size", "100");
        properties.setProperty("browser.headless", "true");
        properties.setProperty("use.javascript.injection", "true");
        properties.setProperty("use.incremental.input", "true");
    }

    public static String getTargetUrl() {
        return properties.getProperty("target.url");
    }

    public static String getInputSelector() {
        return properties.getProperty("input.selector");
    }

    public static String getButtonSelector() {
        return properties.getProperty("button.selector");
    }

    public static int getThreadCount() {
        return Integer.parseInt(properties.getProperty("thread.count", "4"));
    }

    public static int getBatchSize() {
        return Integer.parseInt(properties.getProperty("batch.size", "100"));
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(properties.getProperty("browser.headless", "true"));
    }

    public static boolean useJavaScriptInjection() {
        return Boolean.parseBoolean(properties.getProperty("use.javascript.injection", "true"));
    }

    public static boolean useIncrementalInput() {
        return Boolean.parseBoolean(properties.getProperty("use.incremental.input", "true"));
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}