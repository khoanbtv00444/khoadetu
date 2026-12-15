package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Quản lý ChromeDriver (hỗ trợ Headless), chụp ảnh màn hình và xuất Extent Report cho Selenium.
 */
public final class SeleniumReportHelper {

    private static ExtentReports extent;

    private SeleniumReportHelper() {
    }

    public static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getenv("CI"))
                || Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1440,900");
        }
        WebDriver driver = new ChromeDriver(options);
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportDir = new File("target/reports");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("target/reports/selenium-extent-report.html");
            spark.config().setDocumentTitle("Course Hub Mini - Selenium E2E Report");
            spark.config().setReportName("SOF309 Selenium POM UI Automation Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Course Hub Mini (SOF309)");
            extent.setSystemInfo("Framework", "Selenium WebDriver 4 + POM + JUnit 5");
        }
        return extent;
    }

    public static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    public static Path captureScreenshot(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Path dir = Paths.get("target/reports/screenshots");
            Files.createDirectories(dir);
            String safeName = name.replaceAll("[^A-Za-z0-9._-]", "_");
            Path destination = dir.resolve(safeName + "_" + System.currentTimeMillis() + ".png");
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            return destination;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể lưu screenshot: " + e.getMessage(), e);
        }
    }

    public static void logWithScreenshot(ExtentTest test, Status status, String message, WebDriver driver, String shotName) {
        if (test == null) {
            return;
        }
        Path shot = captureScreenshot(driver, shotName);
        if (shot != null) {
            String relativePath = "screenshots/" + shot.getFileName().toString();
            test.log(status, message, MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
        } else {
            test.log(status, message);
        }
    }
}
