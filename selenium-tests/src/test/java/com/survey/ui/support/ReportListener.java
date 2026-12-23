package com.survey.ui.support;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/** Writes target/selenium-report.html. A failed test gets a screenshot inside the report. */
public class ReportListener implements ITestListener {

    private final ExtentReports report = new ExtentReports();

    public ReportListener() {
        report.attachReporter(new ExtentSparkReporter("target/selenium-report.html"));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        entry(result).pass("Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest entry = entry(result);
        entry.fail(result.getThrowable());
        // TestNG calls this before closeBrowser, so the browser still shows the failed page.
        if (((BaseTest) result.getInstance()).driver() instanceof TakesScreenshot browser) {
            String image = browser.getScreenshotAs(OutputType.BASE64);
            entry.fail("Page when it failed", MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        entry(result).skip(result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        report.flush();
    }

    private ExtentTest entry(ITestResult result) {
        String data = result.getParameters().length == 0 ? "" : " " + Arrays.toString(result.getParameters());
        return report.createTest(result.getMethod().getMethodName() + data);
    }
}
