package com.taskflow.tests;

import com.taskflow.base.BaseTest;
import com.taskflow.pages.DashboardPage;
import com.taskflow.pages.LoginPage;
import com.taskflow.pages.TaskFormPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TaskFlowTests extends BaseTest {

    private static final String TASK_TITLE = "Automate Regression Suite";
    private static final String UPDATED_TITLE = "Automate Regression Suite v2";

    private DashboardPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("admin", "admin123");
        DashboardPage dashboard = new DashboardPage(driver);
        Assert.assertTrue(dashboard.isDashboardVisible(), "Dashboard should be visible after login");
        return dashboard;
    }

    @Test(priority = 1)
    public void TC01_UserLoginAuthentication() {
        test = extent.createTest("TC_01 - User Login Authentication (Invalid & Valid)");
        LoginPage loginPage = new LoginPage(driver);

        logger.info("Testing invalid login credentials");
        loginPage.login("wronguser", "wrongpass");
        String err = loginPage.getErrorMessage();
        Assert.assertEquals(err, "Invalid username or password");
        test.info("Verified invalid login error: " + err);

        logger.info("Testing valid login credentials");
        loginPage.login("admin", "admin123");
        DashboardPage dashboard = new DashboardPage(driver);
        Assert.assertTrue(dashboard.isDashboardVisible(), "Dashboard did not load");
        test.info("Valid login succeeded and Dashboard loaded");
    }

    @Test(priority = 2)
    public void TC02_CreateNewTask() {
        test = extent.createTest("TC_02 - Create New Task with Priority and Due Date");
        DashboardPage dashboard = loginAsAdmin();

        TaskFormPage form = new TaskFormPage(driver);
        form.fillAndSaveTask(TASK_TITLE, "Cover all 6 STQA scenarios", "High", "2026-12-30");
        Assert.assertEquals(dashboard.waitForToastMessage("Task Created"), "Task Created");
        dashboard.waitForTaskPresent(TASK_TITLE);
        Assert.assertTrue(dashboard.isTaskPresent(TASK_TITLE), "Created task not found in list");
        test.info("Created and verified task: " + TASK_TITLE);
    }

    @Test(priority = 3)
    public void TC03_SearchAndFilterTasks() {
        test = extent.createTest("TC_03 - Search and Filter Tasks by Keyword and Status");
        DashboardPage dashboard = loginAsAdmin();

        dashboard.searchAndFilter("Regression", "To Do");
        dashboard.waitForTaskCount(1);
        Assert.assertEquals(dashboard.getVisibleTaskCount(), 1, "Expected exactly 1 matching task");
        Assert.assertTrue(dashboard.isTaskPresent(TASK_TITLE), "Filtered task should be visible");
        test.info("Filtered tasks by keyword 'Regression' and status 'To Do'");
    }

    @Test(priority = 4)
    public void TC04_UpdateTaskStatusWorkflow() {
        test = extent.createTest("TC_04 - Update Task Status Workflow (To Do -> In Progress -> Done)");
        DashboardPage dashboard = loginAsAdmin();

        dashboard.changeTaskStatus(TASK_TITLE, "In Progress");
        Assert.assertEquals(dashboard.waitForToastMessage("Status Updated"), "Status Updated");
        dashboard.waitForTaskStatus(TASK_TITLE, "In Progress");
        Assert.assertEquals(dashboard.getTaskStatusBadge(TASK_TITLE), "In Progress");
        test.info("Moved task to In Progress");

        dashboard.changeTaskStatus(TASK_TITLE, "Done");
        dashboard.waitForTaskStatus(TASK_TITLE, "Done");
        Assert.assertEquals(dashboard.getTaskStatusBadge(TASK_TITLE), "Done");
        test.info("Moved task to Done");
    }

    @Test(priority = 5)
    public void TC05_EditAndDeleteTask() {
        test = extent.createTest("TC_05 - Edit and Delete an Existing Task");
        DashboardPage dashboard = loginAsAdmin();

        dashboard.clickEditForTask(TASK_TITLE);
        TaskFormPage form = new TaskFormPage(driver);
        form.fillAndSaveTask(UPDATED_TITLE, "Updated description", "Medium", "2026-12-31");
        Assert.assertEquals(dashboard.waitForToastMessage("Task Updated"), "Task Updated");
        dashboard.waitForTaskPresent(UPDATED_TITLE);
        test.info("Edited task title to: " + UPDATED_TITLE);

        dashboard.clickDeleteForTask(UPDATED_TITLE);
        Assert.assertEquals(dashboard.waitForToastMessage("Task Deleted"), "Task Deleted");
        dashboard.waitForTaskAbsent(UPDATED_TITLE);
        Assert.assertFalse(dashboard.isTaskPresent(UPDATED_TITLE), "Task should be deleted");
        test.info("Deleted task and verified removal");
    }

    @Test(priority = 6)
    public void TC06_FormValidationAndLogoutCheck() {
        test = extent.createTest("TC_06 - Form Validation and Logout Session Check");
        DashboardPage dashboard = loginAsAdmin();

        TaskFormPage form = new TaskFormPage(driver);
        form.clickSaveEmpty();
        Assert.assertEquals(form.getFormError(), "Task title is required");
        test.info("Verified empty task title validation error");

        dashboard.logout();
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginSectionDisplayed(), "Should redirect to login after logout");
        test.info("Verified logout redirects to login screen");
    }
}