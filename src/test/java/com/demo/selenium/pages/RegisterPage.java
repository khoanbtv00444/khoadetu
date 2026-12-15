package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object Model cho trang Đăng ký (/register).
 */
public class RegisterPage extends BasePage {

    private final By txtUsername = By.id("username");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By btnRegister = By.id("btn-register");
    private final By linkLogin = By.id("link-login");
    private final By lblError = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(txtUsername, username);
        type(txtEmail, email);
        type(txtPassword, password);
        type(txtConfirmPassword, confirmPassword);
        click(btnRegister);
    }

    public void goToLogin() {
        click(linkLogin);
    }

    public String getErrorMessage() {
        return getText(lblError);
    }
}
