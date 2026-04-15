package com.demo.tests;

import com.demo.framework.factories.PlaywrightFactory;
import com.demo.framework.pages.InventoryPage;
import com.demo.framework.pages.LoginPage;
import com.demo.framework.reporting.ExtentReportManager;
import com.demo.framework.utils.ArtifactUtils;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Path;

public abstract class BaseTest {

    protected LoginPage loginPage;
    protected InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        PlaywrightFactory.initializeBrowser();
        loginPage = new LoginPage();
        inventoryPage = new InventoryPage();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (!result.isSuccess()) {
            Path screenshot = ArtifactUtils.captureScreenshot(testName);
            if (screenshot != null) {
                result.setAttribute("screenshotPath", screenshot.toAbsolutePath().toString());
                Reporter.log("Screenshot saved at: " + screenshot.toAbsolutePath(), true);
            }

            Path trace = PlaywrightFactory.stopTracing(testName, true);
            if (trace != null) {
                result.setAttribute("tracePath", trace.toAbsolutePath().toString());
                Reporter.log("Trace saved at: " + trace.toAbsolutePath(), true);
            }
        } else {
            PlaywrightFactory.stopTracing(testName, false);
        }

        ExtentReportManager.attachArtifacts(result);
        ExtentReportManager.unloadTest();
        PlaywrightFactory.closeBrowser();
    }
}
