
package tests;

import com.microsoft.playwright.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginTest {

    // Browser DataProvider
    // Every test will run once on Chromium and once on Edge

    @DataProvider(name = "browsers")
    public Object[][] browsers() {
        return new Object[][]{
                {"chromium"},
                {"msedge"}
        };
    }

    // Common method to launch the selected browser
    // Headed locally, Headless on GitHub Actions

    private Browser launchBrowser(Playwright playwright, String browserName) {

        boolean isCI = Boolean.parseBoolean(System.getenv("CI"));

        BrowserType.LaunchOptions options =
                new BrowserType.LaunchOptions().setHeadless(isCI);

        if (browserName.equals("msedge")) {
            options.setChannel("msedge");
        }

        return playwright.chromium().launch(options);
    }

    @Test(dataProvider = "browsers")
    public void validLoginTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void invalidPasswordTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void invalidEmailTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void emptyCredentialsTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void emptyEmailTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void emptyPasswordTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void invalidEmailFormatTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void passwordCaseSensitivityTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
    }

    @Test(dataProvider = "browsers")
    public void emptyOtpTest(String browserName) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = launchBrowser(playwright, browserName);
            Page page = browser.newPage();
            LoginPage loginPage = new LoginPage(page);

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

            browser.close();
        }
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
