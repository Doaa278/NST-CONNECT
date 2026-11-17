
package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

public class LoginPage {

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate(
                "https://stg-nstcc.nstfi.app/login",
                new Page.NavigateOptions().setWaitUntil(
                        WaitUntilState.DOMCONTENTLOADED
                )
        );
    }

    public void enterEmail(String email) {
        page.getByTestId("signin-email").fill(email);
    }

    public void enterPassword(String password) {
        page.getByTestId("signin-password").fill(password);
    }

    public void clickSignIn() {
        page.getByTestId("signin-submit").click();
    }

    public boolean isMfaVisible() {
        return page.getByText(
                "Enter your code",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    public void enterOtp(String otp) {
        for (int i = 1; i <= 6; i++) {
            page.getByRole(
                    AriaRole.TEXTBOX,
                    new Page.GetByRoleOptions().setName("Digit " + i + " of")
            ).fill(String.valueOf(otp.charAt(i - 1)));
        }
    }

    public void clickMfaSubmit() {
        page.getByTestId("mfa-submit").click();
    }

    public boolean isMfaSubmitEnabled() {
        return page.getByTestId("mfa-submit").isEnabled();
    }

    public boolean isInvalidLoginMessageVisible() {
        return page.getByText(
                "Email or password does not match.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    public boolean isPasswordValidationMessageVisible() {
        return page.getByText(
                "Check the password and try again.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    public boolean isEmailRequiredMessageVisible() {
        return page.locator("#signin-email-error").isVisible();
    }

    public boolean isPasswordRequiredMessageVisible() {
        return page.locator("#signin-password-error").isVisible();
    }

    public boolean isRequiredMessageVisible() {
        return isEmailRequiredMessageVisible()
                && isPasswordRequiredMessageVisible();
    }

    public boolean isEmailFormatValidationVisible() {
        return page.locator("#signin-email-error").isVisible();
    }
    public boolean isInvalidOtpMessageVisible() {
        return page.getByText(
                "That code did not match.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    public boolean isInvalidOtpDescriptionVisible() {
        return page.getByText(
                "The MFA code is incorrect.",
                new Page.GetByTextOptions().setExact(true)
        ).isVisible();
    }

    public boolean isMfaStillVisible() {
        return isMfaVisible();
    }

}
