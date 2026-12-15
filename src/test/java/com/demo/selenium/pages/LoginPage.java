package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object Model cho trang Đăng nhập (/login).
 */
public class LoginPage extends BasePage {

    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.id("btn-login");
    private final By linkRegister = By.id("link-register");
    private final By lblError = By.id("error-msg");
    private final By lblSuccess = By.id("success-msg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
    }

    public void login(String username, String password) {
        type(txtUsername, username);
        type(txtPassword, password);
        click(btnLogin);
    }

    public void goToRegister() {
        click(linkRegister);
    }

    public String getErrorMessage() {
        return getText(lblError);
    }

    public String getSuccessMessage() {
        return getText(lblSuccess);
    }
}
