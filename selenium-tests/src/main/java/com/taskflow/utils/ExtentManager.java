package com.taskflow.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/ExtentReport.html");
            spark.config().setReportName("TaskFlow STQA Automation Report");
            spark.config().setDocumentTitle("STQA Capstone Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "TaskFlow Localhost");
            extent.setSystemInfo("Framework", "Selenium + TestNG + POM + Log4j2");
        }
        return extent;
    }
}