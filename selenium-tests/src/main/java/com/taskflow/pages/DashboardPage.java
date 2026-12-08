package com.taskflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DashboardPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By dashboardSection = By.id("dashboard-section");
    private By logoutBtn = By.id("logout-btn");
    private By toast = By.id("toast");
    private By searchInput = By.id("search-input");
    private By statusFilter = By.id("status-filter");
    private By filterBtn = By.id("filter-btn");
    private By taskCards = By.cssSelector(".task-card");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isDashboardVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardSection)).isDisplayed();
    }

    public String getToastMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(toast)).getText().trim();
    }

    public String waitForToastMessage(String expectedMessage) {
        wait.until(ExpectedConditions.textToBe(toast, expectedMessage));
        return driver.findElement(toast).getText().trim();
    }

    public boolean isTaskPresent(String title) {
        By locator = By.xpath("//strong[@class='task-title-text' and text()='" + title + "']");
        return !driver.findElements(locator).isEmpty();
    }

    public void waitForTaskPresent(String title) {
        By locator = By.xpath("//strong[@class='task-title-text' and text()='" + title + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void waitForTaskAbsent(String title) {
        By locator = By.xpath("//strong[@class='task-title-text' and text()='" + title + "']");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void searchAndFilter(String keyword, String status) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        search.clear();
        search.sendKeys(keyword);
        new Select(driver.findElement(statusFilter)).selectByVisibleText(status);
        driver.findElement(filterBtn).click();
    }

    public int getVisibleTaskCount() {
        return driver.findElements(taskCards).size();
    }

    public void waitForTaskCount(int expectedCount) {
        wait.until(ExpectedConditions.numberOfElementsToBe(taskCards, expectedCount));
    }

    public void changeTaskStatus(String title, String newStatus) {
        By selectLocator = By.xpath("//div[@class='task-card'][.//strong[text()='" + title + "']]//select[@class='status-select']");
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(selectLocator));
        new Select(dropdown).selectByVisibleText(newStatus);
    }

    public void waitForTaskStatus(String title, String expectedStatus) {
        By badgeLocator = By.xpath("//div[@class='task-card'][.//strong[text()='" + title + "']]//span[contains(@class,'task-status-badge')]");
        wait.until(ExpectedConditions.textToBe(badgeLocator, expectedStatus));
    }

    public String getTaskStatusBadge(String title) {
        By badgeLocator = By.xpath("//div[@class='task-card'][.//strong[text()='" + title + "']]//span[contains(@class,'task-status-badge')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(badgeLocator)).getText().trim();
    }

    public void clickEditForTask(String title) {
        By editLocator = By.xpath("//div[@class='task-card'][.//strong[text()='" + title + "']]//button[contains(@class,'edit-btn')]");
        wait.until(ExpectedConditions.elementToBeClickable(editLocator)).click();
    }

    public void clickDeleteForTask(String title) {
        By deleteLocator = By.xpath("//div[@class='task-card'][.//strong[text()='" + title + "']]//button[contains(@class,'delete-btn')]");
        wait.until(ExpectedConditions.elementToBeClickable(deleteLocator)).click();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutBtn)).click();
    }
}