package com.automation.booker.report;

import com.automation.booker.config.ConfigManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentManager {

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {}

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            Path reportPath = Path.of(ConfigManager.getReportPath());
            try {
                if (reportPath.getParent() != null) {
                    Files.createDirectories(reportPath.getParent());
                }
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo crear el directorio del reporte: " + reportPath, e);
            }

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toFile());
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("Restful Booker - REST Assured Report");
            spark.config().setReportName("API E2E Automation Report (Restful Booker)");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("Base URL", ConfigManager.getBaseUrl());
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Framework", "REST Assured 5.5 + JUnit 5");
        }
        return extentReports;
    }

    public static void setCurrentTest(ExtentTest test) {
        CURRENT_TEST.set(test);
    }

    public static ExtentTest getCurrentTest() {
        return CURRENT_TEST.get();
    }

    public static void removeCurrentTest() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
