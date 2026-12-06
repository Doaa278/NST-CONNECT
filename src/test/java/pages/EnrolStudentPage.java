
package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;

public class EnrolStudentPage {

    private final Page page;

    public EnrolStudentPage(Page page) {
        this.page = page;
    }

    // Open Students page
    public void openStudentsPage() {

        // Expand Students menu
        page.getByTestId("rail-group-students").click();

        // Click the exact Students link
        page.getByTestId("console-rail").getByRole(
                AriaRole.LINK,
                new Locator.GetByRoleOptions()
                        .setName("Students")
                        .setExact(true)
        ).click();
    }

    // Open Enrol Student form
    public void openEnrolStudentForm() {
        page.getByTestId("students-enrol-button").click();
    }

    // Enter student code
    public void enterStudentCode(String studentCode) {
        page.getByTestId("students-enrol-code").fill(studentCode);
    }

    // Enter date of birth
    public void enterDateOfBirth(String dateOfBirth) {
        page.getByTestId("students-enrol-dob").fill(dateOfBirth);
    }

    // Enter full name
    public void enterFullName(String fullName) {
        page.getByTestId("students-enrol-name").fill(fullName);
    }

    // Select gender
    public void selectGender(String gender) {

        page.getByRole(
                AriaRole.COMBOBOX,
                new Page.GetByRoleOptions()
                        .setName("Gender")
        ).click();

        page.getByText(
                gender,
                new Page.GetByTextOptions()
                        .setExact(true)
        ).click();
    }

    // Select grade
    public void selectGrade(String grade) {

        page.getByRole(
                AriaRole.COMBOBOX,
                new Page.GetByRoleOptions()
                        .setName("Grade")
        ).click();

        page.getByText(
                grade,
                new Page.GetByTextOptions()
                        .setExact(true)
        ).click();
    }

    // Select section
    public void selectSection(String section) {

        page.getByRole(
                AriaRole.COMBOBOX,
                new Page.GetByRoleOptions()
                        .setName("Section")
        ).click();

        page.getByText(
                section,
                new Page.GetByTextOptions()
                        .setExact(true)
        ).click();
    }

    // Click Enrol button
    public void clickEnrol() {

        page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions()
                        .setName("Enrol")
                        .setExact(true)
        ).click();
    }
}
