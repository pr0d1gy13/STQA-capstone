describe("TaskFlow Cypress E2E Scenario - Login, Create & Delete Task", () => {
  it("logs in as admin, creates a new task, verifies it, and cleans up", () => {
    const taskTitle = "Cypress E2E Verification Task";

    cy.visit("/");

    // Login
    cy.get("#username").type("admin");
    cy.get("#password").type("admin123");
    cy.get("#login-btn").click();

    // Verify Dashboard loaded
    cy.get("#dashboard-section").should("be.visible");

    // Create Task
    cy.get("#task-title").type(taskTitle);
    cy.get("#task-desc").type("Automated via Cypress");
    cy.get("#task-priority").select("High");
    cy.get("#task-due").type("2026-12-28");
    cy.get("#save-task-btn").click();

    // Assert toast and task visibility
    cy.get("#toast").should("be.visible").and("contain", "Task Created");
    cy.contains(".task-title-text", taskTitle).should("be.visible");

    // Clean up by deleting the task
    cy.contains(".task-card", taskTitle).find(".delete-btn").click();
    cy.get("#toast").should("be.visible").and("contain", "Task Deleted");
    cy.contains(".task-title-text", taskTitle).should("not.exist");
  });
});