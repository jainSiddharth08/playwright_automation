package com.demo.framework.constants;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public final class FrameworkConstants {

    public static final Path PROJECT_ROOT = Paths.get(System.getProperty("user.dir"));
    public static final Path CONFIG_FILE_PATH = PROJECT_ROOT.resolve("src/test/resources/config/config.properties");
    public static final Path TEST_DATA_DIR = PROJECT_ROOT.resolve("src/test/resources/testdata");
    public static final Path ARTIFACTS_DIR = PROJECT_ROOT.resolve("build/artifacts");
    public static final Path SCREENSHOT_DIR = ARTIFACTS_DIR.resolve("screenshots");
    public static final Path TRACE_DIR = ARTIFACTS_DIR.resolve("traces");
    public static final Path TESTNG_REPORT_DIR = PROJECT_ROOT.resolve("build/reports/testng");
    public static final Path EXTENT_REPORT_DIR = PROJECT_ROOT.resolve("build/reports/extent");
    public static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private FrameworkConstants() {
    }
}
