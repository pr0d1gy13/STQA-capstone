# TaskFlow — STQA Capstone Project

End-to-end Software Testing and Quality Assurance (STQA) automation suite built around **TaskFlow**, a local Node.js/Express team task tracker. The project integrates UI automation (Selenium POM and Cypress), API performance testing (Apache JMeter), HTML reporting, logging, QA documentation, and a 4-stage Jenkins CI/CD pipeline.

---

## STQA Deliverables Checklist

| # | Deliverable | Implementation | Location |
| :- | :--- | :--- | :--- |
| 1 | Selenium POM Framework (6 Scenarios) | Java 17 + Maven + TestNG + Page Object Model | `selenium-tests/` |
| 2 | Cypress Automation (1 Scenario) | End-to-end Login, Create, Verify & Delete flow | `cypress-tests/cypress/e2e/taskflow.cy.js` |
| 3 | JMeter Load Testing (3 Scenarios) | Load (`GET`), Stress (`POST`), and Spike (`POST`) Thread Groups | `jmeter/taskflow_load_test.jmx` |
| 4 | Extent Reports | ExtentReports 5.1.2 HTML Spark Report | `selenium-tests/reports/ExtentReport.html` |
| 5 | Screenshots & Logging | `TakesScreenshot` utility + Log4j2 file/console logging | `selenium-tests/reports/screenshots/`, `selenium-tests/logs/test.log` |
| 6 | Defect Report | 8 logged functional, security, and async defects (`BUG-001`–`BUG-008`) | `docs/TaskFlow_STQA_Defect_Report_and_RTM.xlsx` |
| 7 | Traceability Matrix (RTM) | Requirement-to-test mapping (`REQ-01`–`REQ-10`, 100% coverage) | `docs/TaskFlow_STQA_Defect_Report_and_RTM.xlsx` |
| 8 | Jenkins Pipeline | Declarative 4-stage CI/CD pipeline with artifact archiving | `Jenkinsfile` |

---

## Project Structure

```text
stqa-capstone/
├── app/
│   ├── public/
│   │   └── index.html                     # TaskFlow frontend UI
│   ├── package.json
│   └── server.js                          # Express REST API (localhost:3000)
├── selenium-tests/
│   ├── pom.xml
│   ├── testng.xml
│   ├── src/main/java/com/taskflow/
│   │   ├── pages/
│   │   │   ├── LoginPage.java
│   │   │   ├── DashboardPage.java
│   │   │   └── TaskFormPage.java
│   │   └── utils/
│   │       ├── DriverFactory.java
│   │       ├── ExtentManager.java
│   │       └── ScreenshotUtil.java
│   ├── src/test/java/com/taskflow/
│   │   ├── base/BaseTest.java
│   │   └── tests/TaskFlowTests.java
│   ├── src/test/resources/log4j2.xml
│   ├── reports/                           # Generated ExtentReport.html & screenshots
│   └── logs/                              # Generated test.log
├── cypress-tests/
│   ├── cypress.config.js
│   └── cypress/e2e/taskflow.cy.js
├── jmeter/
│   ├── taskflow_load_test.jmx             # 3 Thread Groups test plan
│   ├── results/                           # Raw result.jtl output
│   └── html-report/                       # Generated HTML performance dashboard
├── docs/
│   └── TaskFlow_STQA_Defect_Report_and_RTM.xlsx
├── Jenkinsfile
└── README.md
```

---

## Tech Stack

- **Application Under Test:** Node.js, Express, Vanilla HTML/CSS/JS
- **UI & Functional Automation:** Java 17, Maven, Selenium WebDriver 4.25.0, TestNG 7.10.2, Cypress
- **Reporting & Logging:** ExtentReports 5.1.2, Apache Log4j2 2.24.1, Commons IO
- **Performance Testing:** Apache JMeter 5.6.3
- **CI/CD:** Jenkins Declarative Pipeline

---

## Prerequisites

- **Java JDK 17+** and **Apache Maven**
- **Node.js (v18+)** and **npm**
- **Google Chrome**
- **Apache JMeter 5.6+** (`brew install jmeter` on macOS)
- **Jenkins LTS** (`brew services start jenkins-lts` on macOS)

---

## Setup & Execution

### 1. Start the TaskFlow Web App

```bash
cd app
npm install
node server.js
```

- **URL:** `http://localhost:3000`
- **Default Credentials:** `admin` / `admin123`

### 2. Run the Selenium POM Suite (6 Scenarios)

With the TaskFlow server running, open a second terminal:

```bash
cd selenium-tests
mvn clean test
```

To run in headless mode (used by Jenkins):

```bash
mvn clean test -Dheadless=true
```

**Generated Outputs:**
- Extent Report: `selenium-tests/reports/ExtentReport.html`
- Screenshots: `selenium-tests/reports/screenshots/`
- Execution Logs: `selenium-tests/logs/test.log`

### 3. Run the Cypress E2E Test (1 Scenario)

```bash
cd cypress-tests
npm install
npx cypress run
```

### 4. Run the JMeter Load Tests (3 Scenarios)

From the `stqa-capstone/` root directory:

```bash
rm -rf jmeter/results/result.jtl jmeter/html-report/*
jmeter -n -t jmeter/taskflow_load_test.jmx -l jmeter/results/result.jtl -e -o jmeter/html-report
open jmeter/html-report/index.html
```

**Thread Group Configuration:**

| Scenario | Type | Endpoint | Threads (Users) | Ramp-Up | Loops | Total Requests |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| Scenario 1 | Load Test | `GET /api/tasks` | 10 | 5s | 3 | 30 |
| Scenario 2 | Stress Test | `POST /api/tasks` | 20 | 5s | 2 | 40 |
| Scenario 3 | Spike Test | `POST /api/login` | 30 | 2s | 2 | 60 |

---

## Automated Test Coverage

### Selenium POM + TestNG (`TaskFlowTests.java`)
1. **`TC01_UserLoginAuthentication`** — Validates error handling on invalid credentials and successful dashboard redirect on valid admin login.
2. **`TC02_CreateNewTask`** — Creates a new task with title, description, priority, and due date; asserts toast notification and DOM presence.
3. **`TC03_SearchAndFilterTasks`** — Filters tasks by keyword (`Regression`) and status (`To Do`) using explicit element count waits.
4. **`TC04_UpdateTaskStatusWorkflow`** — Transitions a task through `To Do` -> `In Progress` -> `Done`, verifying status badges at each step.
5. **`TC05_EditAndDeleteTask`** — Edits an existing task's details, confirms persistence, deletes the task, and asserts removal from the DOM.
6. **`TC06_FormValidationAndLogoutCheck`** — Verifies empty title submission is blocked with validation feedback and logout redirects back to the login view.

### Cypress (`taskflow.cy.js`)
- **`CY_01`** — Full user workflow covering login, task creation, toast and card verification, deletion, and cleanup assertion.

---

## Jenkins CI/CD Pipeline

The `Jenkinsfile` automates the full QA cycle across four stages:

1. **Start TaskFlow App** — Frees port `3000` and launches `node server.js` in the background.
2. **Run Selenium POM Suite** — Executes `mvn clean test -Dheadless=true` (6/6 tests).
3. **Run Cypress E2E Test** — Executes `npx cypress run` against `localhost:3000`.
4. **Run JMeter Load Tests** — Executes `taskflow_load_test.jmx` in non-GUI CLI mode and generates the HTML performance dashboard.
5. **Post-Build Actions** — Terminates the background Node.js server cleanly and archives the Extent Report and JMeter HTML Report as build artifacts.

---

## QA Documentation

`docs/TaskFlow_STQA_Defect_Report_and_RTM.xlsx` contains three tabs:
- **Executive Summary** — Formula-driven KPI cards, tool coverage breakdown, severity counts, and embedded charts.
- **Traceability Matrix (RTM)** — Maps `REQ-01` through `REQ-10` across Selenium, Cypress, and JMeter tests with pass/fail status and linked defects.
- **Defect Report** — Logs `BUG-001` through `BUG-008` with reproduction steps, expected vs. actual behavior, severity, priority, and current status.

---

## Author

**Mohammed Abdullah Mujibul Haque**
B.Tech Computer Science and Engineering — ITM Skills University, Navi Mumbai