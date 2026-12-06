
package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.LoginPage;
import pages.EnrolStudentPage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CreateStudentTest {

    private Playwright playwright;
    private Browser browser;
    private Page page;

    private LoginPage loginPage;
    private EnrolStudentPage enrolStudentPage;

    private String currentBrowserName = "unknown";

    // Start browser
    private void startBrowser(String browserName) {

        currentBrowserName = browserName;

        playwright = Playwright.create();

        boolean isCI = Boolean.parseBoolean(
                System.getenv().getOrDefault("CI", "false")
        );

        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions()
                        .setHeadless(isCI);

        if (browserName.equals("msedge")) {
            options.setChannel("msedge");
        }

        browser = playwright.chromium().launch(options);

        page = browser.newPage();
        page.setDefaultTimeout(30000);

        // Browser console logs
        page.onConsoleMessage(message ->
                System.out.println(
                        "[BROWSER CONSOLE][" +
                                message.type() + "] " +
                                message.text()
                )
        );

        // Page errors
        page.onPageError(error ->
                System.out.println("[PAGE ERROR] " + error)
        );

        // Failed requests
        page.onRequestFailed(request ->
                System.out.println(
                        "[REQUEST FAILED] " +
                                request.url() +
                                " | " +
                                request.failure()
                )
        );

        loginPage = new LoginPage(page);
        enrolStudentPage = new EnrolStudentPage(page);
    }

    // Browsers
    @DataProvider(name = "browsers")
    public Object[][] browsers() {
        return new Object[][]{
                {"chromium"}
        };
    }

    @Test(dataProvider = "browsers")
    public void createStudentTest(String browserName) {

        startBrowser(browserName);

        // Read environment variables
        String email = System.getenv("NST_EMAIL");
        String password = System.getenv("NST_PASSWORD");
        String otp = System.getenv("NST_OTP");

        Assert.assertNotNull(email, "Please configure NST_EMAIL");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");
        Assert.assertNotNull(otp, "Please configure NST_OTP");

        // Login
        loginPage.open();

        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickSignIn();

        // Wait for MFA page
        Locator mfaTitle = page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        );

        mfaTitle.waitFor();

        System.out.println("MFA page displayed.");

        // Enter OTP
        loginPage.enterOtp(otp);

        System.out.println("OTP entered.");

        // Verify MFA button is enabled
        Assert.assertTrue(
                loginPage.isMfaSubmitEnabled(),
                "MFA submit button is disabled after entering OTP"
        );

        // Submit OTP
        loginPage.clickMfaSubmit();

        System.out.println("MFA submitted.");

        // Wait for School Console
        page.getByTestId("rail-group-students").waitFor();

        System.out.println("Login successful.");

        // Open Students page
        enrolStudentPage.openStudentsPage();

        // Open Enrol Student form
        enrolStudentPage.openEnrolStudentForm();

        // Generate student code
        String studentCode =
                String.valueOf(System.currentTimeMillis()).substring(7);

        // Student test data
        String fullName = "duaa";
        String dateOfBirth = "2020-02-02";
        String gender = "Female";
        String grade = "KG1";
        String section = "A";

        // Fill student information
        enrolStudentPage.enterStudentCode(studentCode);
        enrolStudentPage.enterDateOfBirth(dateOfBirth);
        enrolStudentPage.enterFullName(fullName);
        enrolStudentPage.selectGender(gender);
        enrolStudentPage.selectGrade(grade);
        enrolStudentPage.selectSection(section);

        // Submit enrolment
        enrolStudentPage.clickEnrol();

        // Verify student profile heading
        Locator studentName = page.getByRole(
                AriaRole.HEADING,
                new Page.GetByRoleOptions()
                        .setName(fullName)
                        .setExact(true)
        );

        studentName.waitFor();

        Assert.assertTrue(
                studentName.isVisible(),
                "Student profile was not opened"
        );

        // Verify student status
        Locator enrolledStatus = page.getByText(
                "Enrolled",
                new Page.GetByTextOptions()
                        .setExact(true)
        ).first();

        enrolledStatus.waitFor();

        Assert.assertTrue(
                enrolledStatus.isVisible(),
                "Student status is not Enrolled"
        );

        // Verify grade and section
        String profileText = page.locator("body").innerText();

        Assert.assertTrue(
                profileText.contains(grade + " · " + section),
                "Student grade and section were not displayed correctly"
        );

        // Verify student profile URL
        Assert.assertTrue(
                page.url().matches(".*/students/\\d+$"),
                "Student profile URL is incorrect: " + page.url()
        );

        // Test result
        System.out.println("================================");
        System.out.println("Student created successfully!");
        System.out.println("Name: " + fullName);
        System.out.println("Student Code: " + studentCode);
        System.out.println("Grade: " + grade);
        System.out.println("Section: " + section);
        System.out.println("Status: Enrolled");
        System.out.println("Profile URL: " + page.url());
        System.out.println("================================");
    }

    // Screenshot on failure and cleanup
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        if (page != null && !result.isSuccess()) {

            try {
                Path screenshotDirectory =
                        Paths.get("target", "playwright-artifacts");

                Files.createDirectories(screenshotDirectory);

                Path screenshotPath =
                        screenshotDirectory.resolve(
                                "createStudentTest-" +
                                        currentBrowserName +
                                        ".png"
                        );

                page.screenshot(
                        new Page.ScreenshotOptions()
                                .setPath(screenshotPath)
                                .setFullPage(true)
                );

                System.out.println(
                        "Screenshot saved: " + screenshotPath
                );

            } catch (IOException e) {
                System.out.println(
                        "Could not save screenshot: " + e.getMessage()
                );
            }
        }

        if (browser != null) {
            browser.close();
        }

        if (playwright != null) {
            playwright.close();
        }
    }
}
