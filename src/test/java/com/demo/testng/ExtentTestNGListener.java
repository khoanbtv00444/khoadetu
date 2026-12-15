package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;

/**
 * TestNG Listener tự động xuất Extent Report HTML ra target/reports/testng-extent-report.html.
 */
public class ExtentTestNGListener implements ITestListener {

    private ExtentReports extent;
    private final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        File reportDir = new File("target/reports");
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }
        ExtentSparkReporter spark = new ExtentSparkReporter("target/reports/testng-extent-report.html");
        spark.config().setDocumentTitle("Course Hub Mini - TestNG Servlet Report");
        spark.config().setReportName("SOF309 TestNG Servlet Automation Report");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Project", "Course Hub Mini (SOF309)");
        extent.setSystemInfo("Framework", "TestNG + Mockito");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentTest test = extent.createTest(name, description != null ? description : "");
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (currentTest.get() != null) {
            currentTest.get().log(Status.PASS, "Test PASSED");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (currentTest.get() != null) {
            currentTest.get().log(Status.FAIL, result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (currentTest.get() != null) {
            currentTest.get().log(Status.SKIP, "Test SKIPPED");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
        currentTest.remove();
    }
}
