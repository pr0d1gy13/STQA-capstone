package com.taskflow.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.taskflow.utils.DriverFactory;
import com.taskflow.utils.ExtentManager;
import com.taskflow.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

public class BaseTest {
    protected WebDriver driver;
    protected static ExtentReports extent;
    protected ExtentTest test;
    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static final String BASE_URL = "http://localhost:3000";

    @BeforeSuite
    public void startReport() {
        extent = ExtentManager.getInstance();
        logger.info("=== Starting TaskFlow STQA Test Suite ===");
    }

    @BeforeMethod
    public void setup() {
        driver = DriverFactory.getDriver();
        driver.get(BASE_URL);
        logger.info("Opened URL: " + BASE_URL);
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        String shotPath = ScreenshotUtil.capture(driver, result.getName());
        if (test != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                logger.error("FAILED: " + result.getName(), result.getThrowable());
                test.fail("Test Failed: " + result.getThrowable())
                    .addScreenCaptureFromPath(shotPath);
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                logger.info("PASSED: " + result.getName());
                test.pass("Test Passed")
                    .addScreenCaptureFromPath(shotPath);
            } else {
                test.skip("Test Skipped");
            }
        }
        DriverFactory.quitDriver();
    }

    @AfterSuite
    public void flushReport() {
        if (extent != null) {
            extent.flush();
            logger.info("=== Extent Report generated at reports/ExtentReport.html ===");
        }
    }
}