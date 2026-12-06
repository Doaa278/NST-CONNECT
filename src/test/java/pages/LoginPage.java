
package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

public class LoginPage {

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    // Open login page
    public void open() {
        page.navigate(
                "https://stg-nstcc.nstfi.app/login",
                new Page.NavigateOptions().setWaitUntil(
                        WaitUntilState.DOMCONTENTLOADED
                )
        );
    }

    // Enter email
    public void enterEmail(String email) {
        page.getByTestId("signin-email").fill(email);
    }

    // Enter password
    public void enterPassword(String password) {
        page.getByTestId("signin-password").fill(password);
    }

    // Click Sign In
    public void clickSignIn() {
        page.getByTestId("signin-submit").click();
    }

    // Check if MFA page is visible
    public boolean isMfaVisible() {
        Locator mfaTitle = page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        );

        return mfaTitle.isVisible();
    }

    // Enter OTP code
    public void enterOtp(String otp) {

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "OTP must contain exactly 6 digits"
            );
        }

        // Wait for the first OTP field
        Locator firstDigit = page.getByRole(
                AriaRole.TEXTBOX,
                new Page.GetByRoleOptions()
                        .setName("Digit 1 of")
        );

        firstDigit.waitFor();

        // Fill OTP digits one by one
        for (int i = 1; i <= 6; i++) {

            Locator digitField = page.getByRole(
                    AriaRole.TEXTBOX,
                    new Page.GetByRoleOptions()
                            .setName("Digit " + i + " of")
            );

            digitField.waitFor();

            digitField.fill(
                    String.valueOf(otp.charAt(i - 1))
            );
        }

        // Print confirmation without exposing OTP
        System.out.println("OTP fields filled.");
    }

    // Click MFA Submit
    public void clickMfaSubmit() {

        Locator submitButton =
                page.getByTestId("mfa-submit");

        submitButton.waitFor();

        if (!submitButton.isEnabled()) {
            throw new IllegalStateException(
                    "MFA submit button is still disabled"
            );
        }

        submitButton.click();
    }

    // Check if MFA submit is enabled
    public boolean isMfaSubmitEnabled() {
        return page.getByTestId("mfa-submit").isEnabled();
    }

    // Invalid login message
    public boolean isInvalidLoginMessageVisible() {
        return page.getByText(
                "Email or password does not match.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    // Password validation message
    public boolean isPasswordValidationMessageVisible() {
        return page.getByText(
                "Check the password and try again.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    // Email required message
    public boolean isEmailRequiredMessageVisible() {
        return page.locator("#signin-email-error").isVisible();
    }

    // Password required message
    public boolean isPasswordRequiredMessageVisible() {
        return page.locator("#signin-password-error").isVisible();
    }

    // Both required messages
    public boolean isRequiredMessageVisible() {
        return isEmailRequiredMessageVisible()
                && isPasswordRequiredMessageVisible();
    }

    // Email format validation
    public boolean isEmailFormatValidationVisible() {
        return page.locator("#signin-email-error").isVisible();
    }

    // Invalid OTP message
    public boolean isInvalidOtpMessageVisible() {
        return page.getByText(
                "That code did not match.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    // Invalid OTP description
    public boolean isInvalidOtpDescriptionVisible() {
        return page.getByText(
                "The MFA code is incorrect.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    // Check if MFA is still visible
    public boolean isMfaStillVisible() {
        return isMfaVisible();
    }
}
