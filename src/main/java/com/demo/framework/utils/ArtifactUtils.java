package com.demo.framework.utils;

import com.demo.framework.constants.FrameworkConstants;
import com.demo.framework.factories.PlaywrightFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public final class ArtifactUtils {

    private ArtifactUtils() {
    }

    public static void ensureArtifactDirectoriesExist() {
        try {
            Files.createDirectories(FrameworkConstants.SCREENSHOT_DIR);
            Files.createDirectories(FrameworkConstants.TRACE_DIR);
            Files.createDirectories(FrameworkConstants.TESTNG_REPORT_DIR);
            Files.createDirectories(FrameworkConstants.EXTENT_REPORT_DIR);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to create artifact directories", exception);
        }
    }

    public static Path captureScreenshot(String testName) {
        if (!ConfigLoader.getBoolean("screenshotOnFailure") || PlaywrightFactory.getPage() == null) {
            return null;
        }

        ensureArtifactDirectoriesExist();
        Path screenshotPath = buildArtifactPath(FrameworkConstants.SCREENSHOT_DIR, testName, ".png");
        PlaywrightFactory.getPage()
                .screenshot(new com.microsoft.playwright.Page.ScreenshotOptions()
                        .setFullPage(true)
                        .setPath(screenshotPath));
        return screenshotPath;
    }

    public static Path buildArtifactPath(Path directory, String testName, String extension) {
        String safeFileName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String timestamp = LocalDateTime.now().format(FrameworkConstants.TIMESTAMP_FORMAT);
        return directory.resolve(safeFileName + "-" + timestamp + extension);
    }
}
