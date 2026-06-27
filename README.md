# Automation Framework (SOLID + DRY)
## Java 21 · BDD Cucumber · Allure Reporting · RestAssured · Maven · Jenkins CI/CD

---

## 🎯 Design Principles Applied

| Principle | Implementation |
|-----------|---------------|
| **S** – Single Responsibility | Each class has exactly one reason to change |
| **O** – Open/Closed | New browsers/auth types added via new classes, not modifying existing |
| **L** – Liskov Substitution | All `BrowserFactory` and `AuthStrategy` implementations are interchangeable |
| **I** – Interface Segregation | Small focused interfaces (`BrowserFactory`, `AuthStrategy`) |
| **D** – Dependency Inversion | `ApiClient` depends on `AuthStrategy` interface, not concrete auth classes |
| **DRY** | Zero code duplication — single source of truth for each concern |

---

## 🏗️ Architecture

```
src/test/java/
├── config/
│   └── Configuration.java            ← Singleton config (DRY: single source for all properties)
│
├── core/
│   ├── api/
│   │   ├── ApiClient.java            ← HTTP client (DRY: single execute() for all methods)
│   │   ├── ResponseSpec.java         ← Fluent response assertions (SRP: only validation)
│   │   ├── auth/
│   │   │   ├── AuthStrategy.java     ← Interface (ISP + DIP)
│   │   │   ├── AuthStrategyFactory.java ← Factory (OCP: register new types)
│   │   │   ├── NoAuth.java           ← Null Object pattern
│   │   │   ├── BearerTokenAuth.java  ← Strategy implementation
│   │   │   ├── BasicAuth.java        ← Strategy implementation
│   │   │   ├── ApiKeyAuth.java       ← Strategy implementation
│   │   │   └── OAuth2ClientCredentialsAuth.java ← Strategy + token caching
│   │   └── models/
│   │       └── UserPayload.java      ← DRY: single POJO for request + response
│   │
│   ├── context/
│   │   └── ScenarioContext.java      ← SRP: scenario-scoped shared state only
│   │
│   ├── driver/
│   │   ├── BrowserFactory.java       ← Interface (ISP)
│   │   ├── DriverManager.java        ← SRP: lifecycle only (OCP: registry pattern)
│   │   ├── ChromeBrowserFactory.java ← Strategy implementation
│   │   ├── FirefoxBrowserFactory.java
│   │   └── EdgeBrowserFactory.java
│   │
│   ├── reporting/
│   │   ├── AllureReport.java         ← DRY: ALL Allure operations in ONE place
│   │   └── AllureEnvironmentWriter.java ← SRP: env file generation only
│   │
│   └── ui/
│       ├── BasePage.java             ← DRY: shared element interactions
│       └── pages/
│           ├── LoginPage.java        ← SRP: login interactions only
│           └── HomePage.java         ← SRP: home interactions only
│
├── hooks/
│   └── ScenarioHooks.java           ← DRY: ONE hook file (was 2), ordered by concern
│
├── runners/
│   └── TestRunner.java              ← DRY: ONE runner (was 4), tags via Maven profiles
│
└── stepdefinitions/
    ├── ApiSteps.java                 ← DRY: single sendRequest() method
    ├── LoginSteps.java
    └── HomeSteps.java

src/test/resources/
├── allure/                           ← categories.json, executor.json, environment.properties
├── features/
│   ├── api/                          ← user_api.feature, health_check.feature
│   ├── home.feature
│   └── login.feature
├── schemas/                          ← JSON schemas for API validation
├── testdata/                         ← traceability-matrix.properties
├── config.properties                 ← Base config
├── config-qa.properties              ← Environment override
├── config-staging.properties
├── allure.properties
├── junit-platform.properties
└── logback-test.xml
```

---

## 🔑 DRY Optimizations (Before → After)

| Before (Duplicated) | After (Single Source) |
|---------------------|----------------------|
| `ApiUtils.java` + `ApiClient.java` (2 HTTP clients) | `ApiClient.java` with single `execute()` |
| `AllureUtils` + `AllureLabels` + `AllureReportManager` (3 files) | `AllureReport.java` + `AllureEnvironmentWriter.java` (2 focused files) |
| 4 Runner classes (90% identical annotations) | 1 `TestRunner.java` + Maven profiles |
| `Hooks.java` + `AllureHooks.java` (split hooks) | 1 `ScenarioHooks.java` with ordered hooks |
| `AuthManager` with switch statement (monolith) | Strategy pattern: 1 interface + N implementations |
| `WaitUtils` + `BasePage` (overlapping wait logic) | `BasePage` uses `WebDriverWait` directly |
| `ConfigReader` static util | `Configuration` singleton with env overlay |
| `SchemaValidator` + `ResponseValidator.matchesJsonSchema()` | `ResponseSpec.matchesSchema()` only |
| Repeated `Allure.parameter()` in each step | Single `sendRequest()` → `AllureReport.param()` |

---

## 🚀 How to Run

```bash
# All tests
mvn clean test

# By profile (quality gates)
mvn clean test -Psmoke              # Critical path (100% must pass)
mvn clean test -Pregression         # Full suite (95% threshold)
mvn clean test -Papi                # API only
mvn clean test -Pui                 # UI only

# Custom tags
mvn clean test -Dcucumber.filter.tags="@smoke and @api"

# With environment/browser override
mvn clean test -Psmoke -Dbrowser=firefox -Dheadless=true -Denvironment=staging

# Generate Allure report
mvn allure:serve
```

---

## 🔌 Extending the Framework (OCP)

### Add a new browser:
```java
// 1. Create implementation (no existing code modified)
public class SafariBrowserFactory implements BrowserFactory {
    public WebDriver createDriver(boolean headless) { /* ... */ }
    public String browserName() { return "safari"; }
}

// 2. Register it
DriverManager.register(new SafariBrowserFactory());
```

### Add a new auth strategy:
```java
// 1. Create implementation
public class CustomTokenAuth implements AuthStrategy {
    public void authenticate(RequestSpecification spec) { /* ... */ }
}

// 2. Register in factory
AuthStrategyFactory.register("CUSTOM_TOKEN", CustomTokenAuth::new);
```

### Add a new API test:
```gherkin
# Just write the feature — existing steps handle it
@api @smoke @TC-012 @REQ-FEAT-001
Scenario: Get orders list
  Given the API client is initialized
  And I authenticate with valid credentials
  When I send a GET request to "/api/orders"
  Then the response status code should be 200
  And the response should match JSON schema "orders-schema.json"
```

---

## 📊 Allure Features

- **Categories**: Auto-classifies failures (product defect, infrastructure, auth, schema, performance)
- **Trends**: Historical pass rate across Jenkins builds
- **Flaky Detection**: `rerunFailingTestsCount=1` in Surefire auto-marks flaky tests
- **Traceability**: `@TC-xxx` → TMS, `@REQ-xxx` → Jira, `@BUG-xxx` → Issue tracker
- **API Attachments**: Full request/response via `allure-rest-assured` filter
- **Environment Widget**: Browser, platform, URLs, Java version

---

## 🔄 CI/CD (Jenkinsfile)

```
Checkout → Compile → Smoke (Quality Gate) → Execute Suite → Allure Report → Results Analysis
```

| Gate | Threshold | Failure Action |
|------|-----------|----------------|
| Smoke | 100% | ❌ Block regression |
| Regression | 95% | ⚠️ Mark unstable |
| Sanity | 100% | ❌ Block deployment |
