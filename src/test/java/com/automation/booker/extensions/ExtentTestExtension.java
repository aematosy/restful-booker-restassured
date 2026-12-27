package com.automation.booker.extensions;

import com.automation.booker.report.ExtentManager;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;
import java.util.Set;

public class ExtentTestExtension implements BeforeEachCallback, AfterEachCallback, AfterAllCallback, TestWatcher {

    @Override
    public void beforeEach(ExtensionContext context) {
        String className = context.getTestClass().map(Class::getSimpleName).orElse("UnknownClass");
        String displayName = context.getDisplayName();
        ExtentTest test = ExtentManager.getInstance().createTest(className + " :: " + displayName);

        Set<String> tags = context.getTags();
        if (!tags.isEmpty()) {
            test.assignCategory(tags.toArray(String[]::new));
        }
        test.assignAuthor("REST Assured Automation");
        ExtentManager.setCurrentTest(test);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            test.log(Status.PASS, "Test PASSED: " + context.getDisplayName());
        }
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            test.log(Status.FAIL, cause);
        }
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        ExtentTest test = ExtentManager.getCurrentTest();
        if (test != null) {
            test.log(Status.SKIP, "Test ABORTED: " + cause.getMessage());
        }
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        ExtentTest test = ExtentManager.getInstance().createTest(context.getDisplayName());
        test.log(Status.SKIP, "Test DISABLED: " + reason.orElse("Sin razón especificada"));
    }

    @Override
    public void afterEach(ExtensionContext context) {
        ExtentManager.removeCurrentTest();
    }

    @Override
    public void afterAll(ExtensionContext context) {
        ExtentManager.flush();
    }
}
