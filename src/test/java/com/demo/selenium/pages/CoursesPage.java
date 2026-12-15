package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object Model cho trang Quản lý Khóa học (/courses).
 */
public class CoursesPage extends BasePage {

    private final By lblWelcomeUser = By.id("welcome-user");
    private final By btnLogout = By.id("btn-logout");
    private final By lblError = By.id("error-msg");
    private final By lblSuccess = By.id("success-msg");

    private final By txtCode = By.id("code");
    private final By txtName = By.id("name");
    private final By txtTuition = By.id("tuition");
    private final By txtSlots = By.id("slots");
    private final By txtLevel = By.id("level");
    private final By btnSave = By.id("btn-save");
    private final By btnReset = By.id("btn-reset");

    private final By txtSearchInput = By.id("search-input");
    private final By btnSearch = By.id("btn-search");
    private final By tblCourses = By.id("course-table");

    public CoursesPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/courses");
    }

    public String getWelcomeText() {
        return getText(lblWelcomeUser);
    }

    public void logout() {
        click(btnLogout);
        waitUrlContains("/login");
    }

    public void fillAndSaveCourse(String code, String name, String tuition, String slots, String level) {
        type(txtCode, code);
        type(txtName, name);
        type(txtTuition, tuition);
        type(txtSlots, slots);
        type(txtLevel, level);
        click(btnSave);
        waitForFeedback();
    }

    public void resetForm() {
        click(btnReset);
    }

    public void search(String keyword) {
        type(txtSearchInput, keyword);
        click(btnSearch);
        waitUrlContains("keyword=");
        waitVisible(tblCourses);
    }

    public boolean hasCourseRow(String courseCode) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-course-code='" + courseCode + "']"));
        return !rows.isEmpty();
    }

    public String getRowTextByCode(String courseCode) {
        return waitVisible(By.cssSelector("tr[data-course-code='" + courseCode + "']")).getText();
    }

    public int getCourseRowCount() {
        waitVisible(tblCourses);
        return driver.findElements(By.cssSelector("#course-table tbody tr")).size();
    }

    public void clickEditByCourseCode(String courseCode) {
        By editBtn = By.cssSelector("tr[data-course-code='" + courseCode + "'] button.btn-edit");
        click(editBtn);
    }

    public void clickDeleteByCourseCode(String courseCode) {
        By deleteBtn = By.cssSelector("tr[data-course-code='" + courseCode + "'] button.btn-danger");
        click(deleteBtn);
        waitForFeedback();
    }

    private void waitForFeedback() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(lblSuccess),
                ExpectedConditions.visibilityOfElementLocated(lblError)
        ));
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(lblSuccess).isEmpty();
    }

    public String getSuccessMessage() {
        return getText(lblSuccess);
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(lblError).isEmpty();
    }

    public String getErrorMessage() {
        return getText(lblError);
    }
}
