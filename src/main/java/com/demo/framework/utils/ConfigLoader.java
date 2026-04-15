package com.demo.framework.utils;

import com.demo.framework.constants.FrameworkConstants;
import com.demo.framework.exceptions.FrameworkException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Properties;

public final class ConfigLoader {

    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigLoader() {
    }

    private static void loadProperties() {
        try (InputStream inputStream = Files.newInputStream(FrameworkConstants.CONFIG_FILE_PATH)) {
            PROPERTIES.load(inputStream);
        } catch (IOException exception) {
            throw new FrameworkException(
                    "Unable to load framework configuration from " + FrameworkConstants.CONFIG_FILE_PATH,
                    exception
            );
        }
    }

    public static String get(String key) {
        return System.getProperty(key, PROPERTIES.getProperty(key, "")).trim();
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }
}
