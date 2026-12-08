package com.taskflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By loginSection = By.id("login-section");
    private By usernameInput = By.id("username");
    private By passwordInput = By.id("password");
    private By loginBtn = By.id("login-btn");
    private By loginError = By.id("login-error");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void login(String user, String pass) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).clear();
        driver.findElement(usernameInput).sendKeys(user);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(pass);
        driver.findElement(loginBtn).click();
    }

    public String getErrorMessage() {
        wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(loginError, "")));
        return driver.findElement(loginError).getText().trim();
    }

    public boolean isLoginSectionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(loginSection)).isDisplayed();
    }
}