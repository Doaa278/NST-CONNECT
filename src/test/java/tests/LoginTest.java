
package tests;

import com.microsoft.playwright.*;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LoginTest {

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private LoginPage loginPage;
    private String currentBrowserName;

    // Every test runs on Chromium and Edge
    @DataProvider(name = "browsers")
    public Object[][] browsers() {
        return new Object[][]{
                {"chromium"},
                {"msedge"}
        };
    }

    // Launch the selected browser
    private void startBrowser(String browserName) {

        currentBrowserName = browserName;

        playwright = Playwright.create();

        boolean isCI = Boolean.parseBoolean(System.getenv("CI"));

        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions().setHeadless(isCI);

        if (browserName.equals("msedge")) {
            options.setChannel("msedge");
        }

        browser = playwright.chromium().launch(options);

        page = browser.newPage();

        // Log browser console messages
        page.onConsoleMessage(message ->
                System.out.println(
                        "[BROWSER CONSOLE][" + message.type() + "] "
                                + message.text()
                )
        );

        // Log JavaScript errors
        page.onPageError(error ->
                System.out.println("[PAGE ERROR] " + error)
        );

        // Log failed network requests
        page.onRequestFailed(request ->
                System.out.println(
                        "[REQUEST FAILED] "
                                + request.url()
                                + " | "
                                + request.failure()
                )
        );

        loginPage = new LoginPage(page);
    }

    // Capture diagnostics if a test fails
    @AfterMethod(alwaysRun = true)
    public void captureDiagnostics(ITestResult result) {

        if (result.getStatus() == ITestResult.FAILURE) {

            System.out.println("\n========== TEST FAILURE DIAGNOSTICS ==========");
            System.out.println("Test: " + result.getName());
            System.out.println("Browser: " + currentBrowserName);
            System.out.println("Failure: " + result.getThrowable());

            if (page != null) {

                try {
                    System.out.println("Current URL: " + page.url());
                    System.out.println("Page title: " + page.title());

                    Path screenshotDirectory =
                            Paths.get("target", "playwright-artifacts");

                    Files.createDirectories(screenshotDirectory);

                    String screenshotName =
                            result.getName() + "-" + currentBrowserName + ".png";

                    Path screenshotPath =
                            screenshotDirectory.resolve(screenshotName);

                    page.screenshot(
                            new Page.ScreenshotOptions()
                                    .setPath(screenshotPath)
                                    .setFullPage(true)
                    );

                    System.out.println(
                            "Screenshot saved: " + screenshotPath.toAbsolutePath()
                    );

                } catch (Exception e) {
                    System.out.println(
                            "Could not capture screenshot or page details: "
                                    + e.getMessage()
                    );
                }
            }

            System.out.println("===============================================\n");
        }

        // Close browser after diagnostics
        if (browser != null) {
            browser.close();
            browser = null;
        }

        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
    }

    @Test(dataProvider = "browsers")
    public void validLoginTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        String password = System.getenv("NST_PASSWORD");
        String otp = System.getenv("NST_OTP");

        Assert.assertNotNull(email, "Please configure NST_EMAIL");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");
        Assert.assertNotNull(otp, "Please configure NST_OTP");

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickSignIn();

        page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor();

        Assert.assertTrue(
                loginPage.isMfaVisible(),
                "MFA page was not displayed on " + browserName
        );

        loginPage.enterOtp(otp);
        loginPage.clickMfaSubmit();

        page.waitForURL(url -> !url.contains("/login"));

        Assert.assertFalse(
                page.url().contains("/login"),
                "User was not redirected after successful login on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void invalidPasswordTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        Assert.assertNotNull(email, "Please configure NST_EMAIL");

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.enterPassword("WrongPassword123!");
        loginPage.clickSignIn();

        page.getByText(
                "Email or password does not match.",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor(new Locator.WaitForOptions().setTimeout(5000));

        Assert.assertTrue(
                loginPage.isInvalidLoginMessageVisible(),
                "Invalid login message was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isPasswordValidationMessageVisible(),
                "Password validation message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void invalidEmailTest(String browserName) {

        startBrowser(browserName);

        loginPage.open();
        loginPage.enterEmail("invalid.user@example.com");
        loginPage.enterPassword("TestPassword123!");
        loginPage.clickSignIn();

        page.getByText(
                "Email or password does not match.",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor(new Locator.WaitForOptions().setTimeout(5000));

        Assert.assertTrue(
                loginPage.isInvalidLoginMessageVisible(),
                "Invalid login message was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isPasswordValidationMessageVisible(),
                "Password validation message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );

        Assert.assertFalse(
                loginPage.isMfaVisible(),
                "MFA page should not be displayed for invalid email on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void emptyCredentialsTest(String browserName) {

        startBrowser(browserName);

        loginPage.open();
        loginPage.clickSignIn();

        Assert.assertTrue(
                loginPage.isEmailRequiredMessageVisible(),
                "Email required message was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isPasswordRequiredMessageVisible(),
                "Password required message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void emptyEmailTest(String browserName) {

        startBrowser(browserName);

        String password = System.getenv("NST_PASSWORD");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");

        loginPage.open();
        loginPage.enterPassword(password);
        loginPage.clickSignIn();

        Assert.assertTrue(
                loginPage.isEmailRequiredMessageVisible(),
                "Email required message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );

        Assert.assertFalse(
                loginPage.isMfaVisible(),
                "MFA page should not be displayed on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void emptyPasswordTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        Assert.assertNotNull(email, "Please configure NST_EMAIL");

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.clickSignIn();

        Assert.assertTrue(
                loginPage.isPasswordRequiredMessageVisible(),
                "Password required message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );

        Assert.assertFalse(
                loginPage.isMfaVisible(),
                "MFA page should not be displayed on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void invalidEmailFormatTest(String browserName) {

        startBrowser(browserName);

        loginPage.open();
        loginPage.enterEmail("invalid-email");
        loginPage.enterPassword("TestPassword123!");
        loginPage.clickSignIn();

        Assert.assertTrue(
                loginPage.isEmailFormatValidationVisible(),
                "Email format validation message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );

        Assert.assertFalse(
                loginPage.isMfaVisible(),
                "MFA page should not be displayed on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void passwordCaseSensitivityTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        String password = System.getenv("NST_PASSWORD");

        Assert.assertNotNull(email, "Please configure NST_EMAIL");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");

        String changedPassword = changeCaseOfFirstLetter(password);

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.enterPassword(changedPassword);
        loginPage.clickSignIn();

        page.getByText(
                "Email or password does not match.",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor(new Locator.WaitForOptions().setTimeout(5000));

        Assert.assertTrue(
                loginPage.isInvalidLoginMessageVisible(),
                "Invalid login message was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isPasswordValidationMessageVisible(),
                "Password validation message was not displayed on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/login"),
                "User should remain on the login page on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void emptyOtpTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        String password = System.getenv("NST_PASSWORD");

        Assert.assertNotNull(email, "Please configure NST_EMAIL");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickSignIn();

        page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor();

        Assert.assertTrue(
                loginPage.isMfaVisible(),
                "MFA page was not displayed on " + browserName
        );

        if (loginPage.isMfaSubmitEnabled()) {
            loginPage.clickMfaSubmit();
        }

        Assert.assertTrue(
                page.url().contains("/mfa"),
                "User should remain on the MFA page when OTP is empty on " + browserName
        );
    }

    @Test(dataProvider = "browsers")
    public void invalidOtpTest(String browserName) {

        startBrowser(browserName);

        String email = System.getenv("NST_EMAIL");
        String password = System.getenv("NST_PASSWORD");

        Assert.assertNotNull(email, "Please configure NST_EMAIL");
        Assert.assertNotNull(password, "Please configure NST_PASSWORD");

        // Deliberately incorrect 6-digit OTP
        String wrongOtp = "000000";

        loginPage.open();
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickSignIn();

        page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor();

        Assert.assertTrue(
                loginPage.isMfaVisible(),
                "MFA page was not displayed on " + browserName
        );

        loginPage.enterOtp(wrongOtp);
        loginPage.clickMfaSubmit();

        page.getByText(
                "That code did not match.",
                new Page.GetByTextOptions().setExact(true)
        ).waitFor();

        Assert.assertTrue(
                loginPage.isInvalidOtpMessageVisible(),
                "Invalid OTP message was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isInvalidOtpDescriptionVisible(),
                "MFA incorrect code description was not displayed on " + browserName
        );

        Assert.assertTrue(
                loginPage.isMfaStillVisible(),
                "User should remain on MFA page after entering an incorrect OTP on " + browserName
        );

        Assert.assertTrue(
                page.url().contains("/mfa"),
                "User should remain on the MFA URL after entering an incorrect OTP on " + browserName
        );
    }

    private String changeCaseOfFirstLetter(String password) {

        char[] characters = password.toCharArray();

        for (int i = 0; i < characters.length; i++) {

            if (Character.isLetter(characters[i])) {

                if (Character.isUpperCase(characters[i])) {
                    characters[i] = Character.toLowerCase(characters[i]);
                } else {
                    characters[i] = Character.toUpperCase(characters[i]);
                }

                return new String(characters);
            }
        }

        throw new IllegalArgumentException(
                "Password does not contain any letters"
        );
    }
}
