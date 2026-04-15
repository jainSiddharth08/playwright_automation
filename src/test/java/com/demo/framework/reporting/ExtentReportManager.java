package com.demo.framework.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.reporter.configuration.ViewName;
import com.demo.framework.constants.FrameworkConstants;
import com.demo.framework.utils.ArtifactUtils;
import com.demo.framework.utils.ConfigLoader;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.ISuite;
import org.testng.Reporter;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

public final class ExtentReportManager {

    private static final ConcurrentMap<String, ExtentReports> EXTENT_REPORTS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<String, Path> REPORT_PATHS = new ConcurrentHashMap<>();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static void initializeSuite(ISuite suite) {
        ArtifactUtils.ensureArtifactDirectoriesExist();
        String suiteName = suite.getName();
        Path reportPath = FrameworkConstants.EXTENT_REPORT_DIR.resolve(toSafeName(suiteName) + ".html");

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath.toString())
                .viewConfigurer()
                .viewOrder()
                .as(new ViewName[]{ViewName.DASHBOARD, ViewName.TEST, ViewName.EXCEPTION, ViewName.CATEGORY, ViewName.DEVICE, ViewName.LOG})
                .apply();

        sparkReporter.config().setDocumentTitle("Playwright Automation Report");
        sparkReporter.config().setReportName(suiteName);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setTimelineEnabled(true);

        ExtentReports extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Framework", "Playwright + Java + TestNG");
        extentReports.setSystemInfo("Browser", ConfigLoader.get("browser"));
        extentReports.setSystemInfo("Headless", ConfigLoader.get("headless"));
        extentReports.setSystemInfo("Base URL", ConfigLoader.get("baseUrl"));
        extentReports.setSystemInfo("Java", System.getProperty("java.version"));
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));

        EXTENT_REPORTS.put(suiteName, extentReports);
        REPORT_PATHS.put(suiteName, reportPath);
    }

    public static void createTest(ITestResult result) {
        String suiteName = suiteName(result);
        ExtentReports extentReports = EXTENT_REPORTS.get(suiteName);
        if (extentReports == null) {
            return;
        }

        ITestNGMethod method = result.getMethod();
        String displayName = method.getMethodName();
        ExtentTest extentTest = extentReports.createTest(displayName, method.getDescription());
        extentTest.assignDevice(ConfigLoader.get("browser"));

        String[] groups = method.getGroups();
        if (groups != null && groups.length > 0) {
            extentTest.assignCategory(groups);
        }

        extentTest.info("Test class: " + method.getRealClass().getSimpleName());
        extentTest.info("Parameters: " + formatParameters(result.getParameters()));
        CURRENT_TEST.set(extentTest);
    }

    public static void markSuccess(ITestResult result) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }

        extentTest.pass("Test passed.");
        appendReporterLogs(result);
    }

    public static void markFailure(ITestResult result) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }

        if (result.getThrowable() != null) {
            extentTest.fail(result.getThrowable());
        } else {
            extentTest.fail("Test failed.");
        }
        appendReporterLogs(result);
    }

    public static void markSkipped(ITestResult result) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }

        if (result.getThrowable() != null) {
            extentTest.skip(result.getThrowable());
        } else {
            extentTest.skip("Test skipped.");
        }
        appendReporterLogs(result);
    }

    public static void attachArtifacts(ITestResult result) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }

        String screenshotPath = stringAttribute(result, "screenshotPath");
        if (screenshotPath != null && !screenshotPath.isBlank()) {
            String relativeScreenshotPath = relativizeAgainstReport(result, Path.of(screenshotPath));
            extentTest.fail(MediaEntityBuilder.createScreenCaptureFromPath(relativeScreenshotPath).build());
        }

        String tracePath = stringAttribute(result, "tracePath");
        if (tracePath != null && !tracePath.isBlank()) {
            extentTest.info("Trace: " + relativizeAgainstReport(result, Path.of(tracePath)));
        }
    }

    public static void unloadTest() {
        CURRENT_TEST.remove();
    }

    public static void flushSuite(ISuite suite) {
        ExtentReports extentReports = EXTENT_REPORTS.remove(suite.getName());
        Path reportPath = REPORT_PATHS.remove(suite.getName());

        if (extentReports != null) {
            extentReports.flush();
        }

        if (reportPath != null) {
            System.out.println("Extent report generated at: " + reportPath.toAbsolutePath());
        }
    }

    private static void appendReporterLogs(ITestResult result) {
        ExtentTest extentTest = CURRENT_TEST.get();
        if (extentTest == null) {
            return;
        }

        Reporter.getOutput(result).stream()
                .filter(Objects::nonNull)
                .filter(log -> !log.isBlank())
                .forEach(extentTest::info);
    }

    private static String stringAttribute(ITestResult result, String attributeName) {
        Object attribute = result.getAttribute(attributeName);
        return attribute == null ? null : attribute.toString();
    }

    private static String relativizeAgainstReport(ITestResult result, Path artifactPath) {
        Path reportPath = REPORT_PATHS.get(suiteName(result));
        if (reportPath == null) {
            return artifactPath.toString();
        }

        return reportPath.getParent()
                .toAbsolutePath()
                .normalize()
                .relativize(artifactPath.toAbsolutePath().normalize())
                .toString()
                .replace("\\", "/");
    }

    private static String suiteName(ITestResult result) {
        return result.getTestContext().getSuite().getName();
    }

    private static String formatParameters(Object[] parameters) {
        if (parameters == null || parameters.length == 0) {
            return "No parameters";
        }

        return Arrays.stream(parameters)
                .map(parameter -> parameter == null ? "null" : parameter.toString())
                .collect(Collectors.joining(" | "));
    }

    private static String toSafeName(String value) {
        return value.replaceAll("[^a-zA-Z0-9._-]", "_").toLowerCase();
    }
}
