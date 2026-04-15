package com.demo.framework.listeners;

import com.demo.framework.utils.ArtifactUtils;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

public class TestListener implements ISuiteListener, ITestListener {

    @Override
    public void onStart(ISuite suite) {
        ArtifactUtils.ensureArtifactDirectoriesExist();
        Reporter.log("Executing suite: " + suite.getName(), true);
    }

    @Override
    public void onTestStart(ITestResult result) {
        Reporter.log("STARTED: " + result.getMethod().getQualifiedName(), true);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Reporter.log("PASSED: " + result.getMethod().getQualifiedName(), true);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Reporter.log("FAILED: " + result.getMethod().getQualifiedName(), true);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Reporter.log("SKIPPED: " + result.getMethod().getQualifiedName(), true);
    }
}
