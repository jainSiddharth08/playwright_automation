package com.demo.framework.listeners;

import com.demo.framework.reporting.ExtentReportManager;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentReportListener implements ISuiteListener, ITestListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentReportManager.initializeSuite(suite);
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReportManager.flushSuite(suite);
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentReportManager.createTest(result);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportManager.markSuccess(result);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentReportManager.markFailure(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentReportManager.markSkipped(result);
    }
}
