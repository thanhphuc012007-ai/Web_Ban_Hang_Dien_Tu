package com.electronicstore.support;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * JUnit 5 extension tao bao cao HTML ExtentReports tai target/extent-reports/index.html.
 * Duoc dang ky tu dong qua META-INF/services + junit-platform.properties.
 */
public class ExtentReportExtension implements BeforeAllCallback, AfterAllCallback,
        BeforeTestExecutionCallback, TestWatcher {

    private static final Path REPORT_DIR = Paths.get("target", "extent-reports").toAbsolutePath().normalize();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static ExtentReports extent;

    @Override
    public synchronized void beforeAll(ExtensionContext context) {
        if (extent == null) {
            try {
                Files.createDirectories(REPORT_DIR);
            } catch (IOException ex) {
                throw new IllegalStateException("Khong the tao thu muc bao cao Extent: " + REPORT_DIR, ex);
            }
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(REPORT_DIR.resolve("index.html").toFile());
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("Electronic Store - Automated Test Report");
            sparkReporter.config().setReportName("Kiem thu nang cao cung AI - Bao cao tu dong");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Project", "Electronic Store");
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Framework", "JUnit 5 + Selenium WebDriver + Spring Boot Test");
        }
    }

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        String className = context.getTestClass().map(Class::getSimpleName).orElse("Unknown");
        CURRENT_TEST.set(extent.createTest(className + " - " + context.getDisplayName()));
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.pass("PASSED");
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.fail(cause);
        }
        CURRENT_TEST.remove();
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.skip(cause);
        }
        CURRENT_TEST.remove();
    }

    @Override
    public synchronized void afterAll(ExtensionContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
