package com.taskflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TaskFormPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By titleInput = By.id("task-title");
    private By descInput = By.id("task-desc");
    private By prioritySelect = By.id("task-priority");
    private By dueInput = By.id("task-due");
    private By saveBtn = By.id("save-task-btn");
    private By formError = By.id("form-error");

    public TaskFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void fillAndSaveTask(String title, String desc, String priority, String dueDate) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(titleInput)).clear();
        driver.findElement(titleInput).sendKeys(title);

        driver.findElement(descInput).clear();
        driver.findElement(descInput).sendKeys(desc);

        new Select(driver.findElement(prioritySelect)).selectByVisibleText(priority);

        driver.findElement(dueInput).clear();
        if (dueDate != null && !dueDate.isEmpty()) {
            driver.findElement(dueInput).sendKeys(dueDate);
        }
        driver.findElement(saveBtn).click();
    }

    public void clickSaveEmpty() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(titleInput)).clear();
        driver.findElement(saveBtn).click();
    }

    public String getFormError() {
        wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(formError, "")));
        return driver.findElement(formError).getText().trim();
    }
}