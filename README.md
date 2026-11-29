# Testomat.io Java Reporter

Run tests with JUnit, TestNG, Cucumber, Karate and automatically publish results, steps, artifacts and metadata to Testomat.

---

## Features

- Automatic test result reporting
- TestId synchronization with Testomat.io
- Test filtering by IDs
- Step-by-step execution reporting
- Artifact uploads (screenshots, logs, videos)
- Shared and public test runs
- Allure integration (via Testomat Allure Adapter)

---

## Supported Frameworks

| Framework | Supported Version | Java Version |
|-----------|------------------|--------------|
| JUnit     | 5.x              | 11+ |
| TestNG    | 7.x              | 11+ |
| Cucumber  | 7.x              | 11+ |
| Karate    | 1.x              | 17+ |
| Karate 2  | 2.x              | 21+ |

---

## Quick Start

### 1. Install Reporter

Add the Testomat reporter dependency that matches your test framework. Detailed setup instructions for JUnit, TestNG, Cucumber, and Karate are provided below.

### JUnit 5

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>java-reporter-junit</artifactId>
    <version><LATEST_STABLE_VERSION></version>
</dependency>
```

### TestNG

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>java-reporter-testng</artifactId>
    <version><LATEST_STABLE_VERSION></version>
</dependency>
```

### Cucumber

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>java-reporter-cucumber</artifactId>
    <version><LATEST_STABLE_VERSION></version>
</dependency>
```

### Karate

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>java-reporter-karate</artifactId>
    <version><LATEST_STABLE_VERSION></version>
</dependency>
```

### Karate 2

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>java-reporter-karate2</artifactId>
    <version><LATEST_STABLE_VERSION></version>
</dependency>
```
Choose only one dependency corresponding to your test framework.

After adding the dependency continue with the framework-specific setup instructions below.

### 2. Configure API Key

Using environment variables:

```bash
export testomatio=tstmt_your_project_api_key
```

Or using `testomatio.properties`:

```properties
testomatio=tstmt_your_project_api_key
testomatio.run.title=Nightly Regression
```

Or pass properties via JVM arguments:

```bash
mvn test \
  -Dtestomatio=tstmt_your_project_api_key \
  -Dtestomatio.run.title="Nightly Regression"
```

### 3. Run Tests

```bash
mvn test
```

If a valid API key is provided reporting starts automatically.

### Disable Reporting

```properties
testomatio.reporting.disable=1
```

---

## Framework Setup

### JUnit

Create:

```text
src/main/resources/junit-platform.properties
```

Add:

```properties
junit.jupiter.extensions.autodetection.enabled=true
```

### TestNG

No additional setup required.

### Cucumber

Register the listener:

```java
@ConfigurationParameter(
    key = PLUGIN_PROPERTY_NAME,
    value = "pretty, io.testomat.cucumber.listener.CucumberListener"
)
```

### Karate

Register the hook factory:

```java
.hookFactory(KarateHookFactory.create())
```

### Karate 2

Register the listener factory:

```java
.listenerFactory(KarateHookFactory.create())
```

---

## Test Code Synchronization

Keeping Test IDs synchronized between your codebase and Testomat.io is strongly recommended.

Use Java Check Tests CLI to:

- Import tests into Testomat.io
- Synchronize Test IDs
- Update existing IDs
- Remove obsolete IDs

### Download and Update IDs

UNIX / macOS:

```bash
export TESTOMATIO_URL=...
export TESTOMATIO=...

curl -L -O \
https://github.com/testomatio/java-check-tests/releases/latest/download/java-check-tests.jar

java -jar java-check-tests.jar update-ids
```

Windows:

```cmd
set TESTOMATIO_URL=...
set TESTOMATIO=...

curl -L -O https://github.com/testomatio/java-check-tests/releases/latest/download/java-check-tests.jar

java -jar java-check-tests.jar update-ids
```

---

## Configuration Options

### Required Settings

   ```properties
    # Your Testomat.io project API key (find it in your project settings)
testomatio=tstmt_your_key_here
   ```

Or provide it as JVM property or ENV variable.  
IMPORTANT: The reporter runs automatically when the `testomatio` API key is configured.

### Customization

Here are the options to customize the reporting in the way you need:

| Setting                            | What it does                          | Default             | Example                                       |
|------------------------------------|---------------------------------------|---------------------|-----------------------------------------------|
| **`testomatio.reporting.disable`** | Disables reporting                    | none                | `true` / `1`                                  |
| **`testomatio.run.title`**         | Custom name for your test run         | `default_run_title` | `"Nightly Regression Tests"`                  |
| **`testomatio.env`**               | Environment name (dev, staging, prod) | _(none)_            | `"staging"`                                   |
| **`testomatio.run.group`**         | Group related runs together           | _(none)_            | `"sprint-23"`                                 |
| **`testomatio.publish`**           | Make results publicly shareable       | _(private)_         | Any not null/empty/"0" string, "0" to disable |

### Advanced Integration

| Setting                             | What it does                             | Example                    |
|-------------------------------------|------------------------------------------|----------------------------|
| **`testomatio.url`**                | Custom Testomat.io URL (for enterprise)  | `https://app.testomat.io/` |
| **`testomatio.run.id`**             | Add results to existing run              | `"run_abc123"`             |
| **`testomatio.create`**             | Auto-create missing tests in Testomat.io | `true` / `1`               |
| **`testomatio.shared.run`**         | Shared run name for team collaboration   | `any_name`                 |
| **`testomatio.shared.run.timeout`** | How long to wait for shared run          | `3600` / `1`               |
| **`testomatio.export.required`**    | Exports your tests code to Testomat.io   | `true` / `1`               |

---


## Test Identification & Titles

Connect your code tests directly to your Testomat.io test cases using simple annotations!
As mentioned above test IDs are recommended to be synced with Java-Check-Tests CLI.
But @Title usage is up to you.

### For JUnit & TestNG

Use `@TestId` and `@Title` annotations to make your tests perfectly trackable:

> **Tip**: With `@TestId` annotations in place you can filter and run specific tests by their IDs see [Test Filtering by ID](#-test-filtering-by-id) below.

```java
import com.testomatio.reporter.annotation.TestId;
import com.testomatio.reporter.annotation.Title;

public class LoginTests {

    @Test
    @TestId("auth-001")
    @Title("User can login with valid credentials")
    public void testValidLogin() {
        // Your test code here
    }

    @Test
    @TestId("auth-002")
    @Title("Login fails with invalid password")
    public void testInvalidPassword() {
        // Your test code here
    }

    @Test
    @Title("User sees helpful error message")  // Just title, auto generated ID
    public void testErrorMessage() {
        // Your test code here
    }
}
```
### Linking Multiple Test Cases

Links test IDs to the current test in the report. This allows you to associate multiple test cases with the current test execution.

```java
    @TestId("aba4b142")
    @LinkTest({"aba4b143", "aba4b144"})
    @Test
    public void test() {
        // Your test code here
    }
```

### For Cucumber

```gherkin
Feature: User Authentication

  @TestId:auth-001
  Scenario: Valid user login
    Given user is on login page
    When user enters valid credentials
    Then user should be logged in successfully

  @TestId:auth-002
  Scenario: Invalid password login
    Given user is on login page
    When user enters invalid password
    Then login should fail

  @TestId:auth-003
  Scenario: Error message display
    Given user is on login page
    When login fails
    Then error message should be displayed
```

### For Karate

```gherkin
Feature: Posts API

  Background:
    * url 'https://jsonplaceholder.typicode.com'
    * def assertStatus = Java.type('helpers.AssertStatus')

  @Title:Get_all_posts @Tpost0001 @Attachments:logs/karate.log
  Scenario: Get all posts
    Given path 'posts'
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response[0].id != null

  @Title:Get_single_post @Tpost0002
  Scenario: Get single post
    Given path 'posts', 1
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response.id == 1

  @Title:Get_comments_for_post @Tpost0003
  Scenario: Get comments for post
    Given path 'posts', 1, 'comments'
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response[0].postId == 1

  @Title:Validate_post_titles @Tpost0004
  Scenario Outline: Validate post titles
    Given path 'posts', <id>
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response.title != null

    Examples:
      | id |
      | 1  |
      | 2  |
      | 3  |

  @Title:Create_post @Tpost0005
  Scenario: Create post
    Given path 'posts'
    And request { title: 'foo', body: 'bar', userId: 1 }
    When method post
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response.id != null

```

## Test Artifacts Support

The Java Reporter supports attaching files (screenshots, logs, videos etc.) to your test results and uploading them to
S3 compatible storage.  
Artifacts handling is enabled by default but it won't affect the run if there are no artifacts provided (see options
below).

### Configuration

Artifacts are stored in external S3 buckets. S3 Access can be configured in **two different ways**:

1. Make configurations on the [Testomat.io](https://app.testomat.io):  
   Choose your project -> click **Settings** button on the left panel -> click **Artifacts** -> Toggle "**Share
   credentials**..."

   ![artifact example](./img/artifactsOnServerTurnOn.png)

2. Provide options as environment variables/jvm property/testomatio.properties file.

> NOTE: Environment variables(env/jvm/testomatio.properties) take precedence over server provided credentials.

| Setting                             | Description                                         | Default                                   |
|-------------------------------------|-----------------------------------------------------|-------------------------------------------|
| `testomatio.artifact.disable`       | Completely disable artifact uploading               | `false`                                   |
| `testomatio.artifact.private`       | Keep artifacts private (no public URLs)             | `false`                                   |
| `testomatio.artifact.sending.delay` | Wait time before uploading test artifacts           | `10000 msec`                              |
| `testomatio.step.artifacts.enabled` | Enables uploading artifacts for test steps          | `false`                                   |
| `s3.force-path-style`               | Use path-style URLs for S3-compatible storage       | `false`                                   |
| `s3.endpoint`                       | Custom endpoint to be used with force-path-style    | `false`                                   |
| `s3.bucket`                         | Provides bucket name for configuration              |                                           |
| `s3.access-key-id`                  | Access key for the bucket                           |                                           |
| `s3.secret.access-key-id`           | Secret access key for the bucket                    |                                           |
| `s3.region`                         | Bucket region                                       | `us-west-1`                               |
| `s3.assume.role.arn`                | AWS IAM role ARN used for AssumeRole authentication |                                           |
| `s3.assume.role.external.id`        | External ID for AssumeRole authentication           |                                           |
| `testomatio.artifact.json.path`     | Custom path to the JSONL export file                | `target/testomat/testomat-artifacts.json` |
| `testomatio.artifact.json.disable`  | Disable JSONL artifact export                       | `false`                                   |

**Note**: S3 credentials can be configured either in properties file or provided automatically on Testomat.io UI.
Environment variables take precedence over server-provided credentials.

### Usage

Use the `Testomatio` facade to attach files to your tests.
Multiple files can be provided to the `Testomatio.artifact(String ...)` method.

```java
import io.testomat.core.facade.Testomatio;

public class MyTest {

    @Test
    public void testWithScreenshot() {
        // Your test logic

        // Attach artifacts (screenshots, logs etc.)
        Testomatio.artifact(
                "/path/to/screenshot.png",
                "/path/to/test.log"
        );
    }
}
```

Karate

```gherkin
  @Attachments:logs/karate.log
  Scenario: Get all posts
    Given path 'posts'
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response[0].id != null
```

Please make sure you provide the path to the artifact file including its extension.

### Using `@Artifact`

This provides a declarative alternative to `Testomatio.artifact(...)`.

Artifacts can also be attached automatically by annotating a method with `@Artifact`.

Supported return types:

- `String` – file path
- `Path`
- `File`

Example:

```java
import io.testomat.core.annotation.Artifact;

@Artifact
public Path screenshot(Path file) {
    return file;
}
```

When the annotated method completes successfully the returned file is automatically collected and uploaded as an artifact.

`@Artifact` can be used:

- At the test level – the artifact is attached to the current test
- Inside a `@Step` method or an active step the artifact is attached to the current step

Example:

```java
@Test
public void loginTest() {
    Path screenshot = takeScreenshot();

    attachTestomatScreenshot(screenshot);
}
```

Step level example:

```java
@Step("Verify dashboard")
public void verifyDashboard() {
    Path screenshot = takeScreenshot();

    attachTestomatScreenshot(screenshot);
}

@Artifact
public Path attachTestomatScreenshot(Path screenshot) {
    return screenshot;
}
```

> **Note:** Methods annotated with `@Artifact` must return a valid file path (`String`, `Path` or `File`). Unsupported return types are ignored.

### How It Works

1. **S3 Upload**: Files are uploaded to your S3 bucket with organized folder structure
2. **Link Generation**: Public URLs are generated and attached to test results
3. Artifacts are visible at the test info on UI

As a result you will see something like this in the UI after the run is completed:

![artifact example](./img/artifactExample.png)

---

## Attaching Meta, Labels and Jira Links to Tests

Besides artifacts, your test results can include custom metadata, labels and Jira issue links.

### Meta

Attach custom key-value metadata to the current test.

```java
import io.testomat.core.facade.Testomatio;

public class MyTest {

    @Test
    public void testWithMeta() {
        // Single field
        Testomatio.meta("environment", "staging");

        // Multiple fields at once
        Testomatio.meta(Map.of(
                "browser", "chrome",
                "feature", "auth"
        ));
    }
}
```

### Labels

Attach labels to the current test. Labels can be used for grouping/filtering on Testomat.io.

```java
    @Test
    public void testWithLabels() {
        // Single label
        Testomatio.label("smoke");

        // Label with value (becomes "severity:critical")
        Testomatio.label("severity", "critical");

        // One label with multiple values
        Testomatio.label("tag", List.of("login", "api"));
    }
```

### Jira Links

Attach Jira issue links to the current test. Each link is added to the test result as a link.

```java
    @Test
    public void testWithJiraLinks() {
        Testomatio.linkJira("https://yourcompany.atlassian.net/browse/PROJ-123");
        // Multiple issues can be attached too
        Testomatio.linkJira("https://yourcompany.atlassian.net/browse/PROJ-124",
                            "https://yourcompany.atlassian.net/browse/PROJ-125");
    }

## Artifact Export

In addition to uploading artifacts directly to Testomat.io the reporter automatically exports artifact metadata to a JSONL file.

The generated file can later be uploaded using the Testomat CLI:

```bash
npx @testomatio/reporter upload-artifacts <json_path>
```

---

## Step-by-Step Reporting

Track detailed test execution flow using the `@Step` annotation.  
Steps provide granular visibility into test logic and help identify exactly where tests succeed or fail.


### Setup

Configure Compile-Time Weaving (CTW) with the AspectJ Maven Plugin:

maven
```xml

<dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjrt</artifactId>
    <version>${aspectj.version}</version>
</dependency>

<plugin>
<groupId>dev.aspectj</groupId>
<artifactId>aspectj-maven-plugin</artifactId>
<version>${aspectj.maven.version}</version>

<configuration>
    <complianceLevel>${java.version}</complianceLevel>
    <source>${java.version}</source>
    <target>${java.version}</target>

    <aspectLibraries>
        <aspectLibrary>
            <groupId>io.testomat</groupId>
            <artifactId>java-reporter-core</artifactId>
        </aspectLibrary>
    </aspectLibraries>
</configuration>

<executions>
    <execution>
        <goals>
            <goal>compile</goal>
            <goal>test-compile</goal>
        </goals>
    </execution>
</executions>

<dependencies>
    <dependency>
        <groupId>org.aspectj</groupId>
        <artifactId>aspectjtools</artifactId>
        <version>${aspectj.version}</version>
    </dependency>
</dependencies>
</plugin>
```

gradle

```groovy
plugins {
    id "io.freefair.aspectj" version "9.5.0"
}

dependencies {
    implementation "org.aspectj:aspectjrt:1.9.24"
}
```

### Basic Usage

Annotate methods with `@Step` to track their execution:

```java
import io.testomat.core.annotation.Step;

public class LoginTest {

    @Test
    public void testUserLogin() {
        openLoginPage();
        enterCredentials("user@example.com", "password123");
        clickLoginButton();
        verifyUserLoggedIn();
    }

    @Step("Open login page")
    private void openLoginPage() {
        driver.get("https://example.com/login");
    }

    @Step("Enter credentials")
    private void enterCredentials(String email, String password) {
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
    }

    @Step("Click login button")
    private void clickLoginButton() {
        driver.findElement(By.id("login-btn")).click();
    }

    @Step("Verify user is logged in")
    private void verifyUserLoggedIn() {
        assertTrue(driver.findElement(By.id("user-profile")).isDisplayed());
    }
}
```

### Parameter Substitution

Use placeholders to make step descriptions dynamic:

**Indexed placeholders** (always work):
```java
@Step("Search for {0} in category {1}")
private void search(String query, String category) {
    // Step will show: "Search for laptop in category electronics"
}
```

**Named placeholders** (require `-parameters` compiler flag):
```java
@Step("Login as {username} with {password}")
private void login(String username, String password) {
    // Step will show: "Login as admin with secret123"
}
```

To enable named placeholders add to `pom.xml`:
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <parameters>true</parameters>
    </configuration>
</plugin>
```

### Setup step logging for Karate tests

```gherkin
  Background
    * def stepMarker = Java.type('io.testomat.karate.marker.StepMarker')
    * def step = stepMarker.mark
```
After this step() can be used as a regular Karate function.

> **Karate 2:** use the `io.testomat.karate2.marker.StepMarker` class instead.

#### Usage without a title
```gherkin
    * step()
    Given path 'posts'
```
Log example: ```path 'posts'```
#### Usage with a title
```gherkin
    * step('Send get request')
    When method get
```
Log example: ``` Send get request```

#### Logging all steps with @LogSteps
If a scenario is annotated with the @LogSteps tag all Karate steps in that scenario will be logged automatically.

#### Example
```gherkin
  Background:
      * url 'https://jsonplaceholder.typicode.com'
      * def assertStatus = Java.type('helpers.AssertStatus')
      * def stepMarker = Java.type('io.testomat.karate.marker.StepMarker')
      * def step = stepMarker.mark

  @Title:Get_all_posts @TestId:Tpost0001 @attachments:logs/karate.log
  Scenario: Get all posts
    * step()
    Given path 'posts'
    * step('Send get request')
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    * step("Check response id is not null")
    And match response[0].id != null

  @Title:Get_single_post @TestId:Tpost0002 @LogSteps
  Scenario: Get single post
    Given path 'posts', 1
    When method get
    Then eval assertStatus.checkStatusCode(responseStatus, 200)
    And match response.id == 1
```

Steps can also be created using `Testomatio.step(stepName, Runnable action)`.

```java
    Testomatio.step("Login", () -> {
        // actions
    });
```

If executed inside another step (including methods annotated with `@Step`) a substep will be created automatically.

```java
    Testomatio.step("Login", () -> {
        // actions
        Testomatio.step("Check page", () -> {
            // actions
        });
    });
```

```java
    @Step("Open login page")
    private void openLoginPage() {
        Testomatio.step("Check page", () -> {
            driver.get("https://example.com/login");
        });
    }
```

### Adding artifacts to steps

Artifacts can be attached to a step using the `artifacts` attribute of the `@Step` annotation.

Methods annotated with `@Artifact` also support step-level attachment when executed inside a step.

```java
@Step(value = "Login", artifacts = {"path_to_artifact1", "path_to_artifact2"})
public void login() {
    // test logic
}
```

Artifacts will be automatically collected after the step execution.

You can also attach artifacts to a step programmatically:

```java
    Testomatio.stepArtifact("path_to_attachment1", "path_to_attachment2");
```

If called inside a step the artifacts will be attached to the current step.

If called after a step finishes it will be attached to the last completed step.

### What You'll See

Steps appear in test reports with:
- Step title
- Execution duration
- Order of execution

This provides complete transparency into test flow and helps debug failures quickly.

---

## HTTP Request Reporting

The Testomat HTTP filter integrates with RestAssured and automatically reports HTTP requests as test steps.

Each request is displayed as a parent step with detailed substeps containing:

- HTTP method
- URL
- Status code
- Request duration
- Request headers
- Response headers
- Request body
- Response body

### Basic usage

```java
given()
    .filter(TestomatHttpFilter.create())
    .when()
    .get("/users");
```

### Custom configuration

```java
given()
    .filter(
        TestomatHttpFilter.builder()
            .headers(false)
            .requestBody(false)
            .onlyFailures(true)
            .build()
    );
```

### Available options

| Option         | Description                                       | Default |
| -------------- | ------------------------------------------------- | ------- |
| `headers`      | Include request and response headers              | `true`  |
| `requestBody`  | Include request body                              | `true`  |
| `responseBody` | Include response body                             | `true`  |
| `onlyFailures` | Report only requests with HTTP status code >= 400 | `false` |

---

## Test Filtering by ID

**JUnit & TestNG only**

> **Note**: 
> <p>Cucumber tests can be filtered using native Cucumber tags functionality (`@tag` in feature files and `cucumber.filter.tags` property).
> <p>Karate supports tagging of features and scenarios using the standard Gherkin tag syntax (@tag). Tags allow you to organize, group and selectively run tests. 

Run specific tests by their `@TestId` values using the `-Dids` parameter. This is useful for:
- Running smoke tests or critical path tests
- Re-running failed tests from previous runs
- Debugging specific test cases
- CI/CD pipelines with test subsets

### Usage

Filter tests by comma-separated test IDs:

```bash
# Run single test
mvn test -Dids=smoke-001

# Run multiple tests
mvn test -Dids=smoke-001,smoke-002,smoke-003

# Combine with other parameters
mvn test \
  -Dids=smoke-001,smoke-002 \
  -Dtestomatio=tstmt_your_key \
  -Dtestomatio.run.title="Smoke Tests"
```

### Example

```java
public class LoginTests {

    @Test
    @TestId("smoke-001")
    public void testValidLogin() {
        // This test will run with -Dids=smoke-001
    }

    @Test
    @TestId("smoke-002")
    public void testInvalidPassword() {
        // This test will run with -Dids=smoke-002
    }

    @Test
    public void testOtherFeature() {
        // This test will be skipped when filtering by IDs
    }
}
```

### Behavior

- **Tests without `@TestId`**: Included when no filter is applied; skipped when `-Dids` is provided
- **Tests with matching IDs**: Always run when their ID is in the filter list
- **Tests with non-matching IDs**: Skipped

---

## Common Usage Scenarios

### Basic Usage

```bash
# Simple run with custom title
mvn test \
  -Dtestomatio=tstmt_your_key \
  -Dtestomatio.run.title="My Feature Tests"
```

### Team Collaboration

```bash
# Shared run that team members can contribute to
mvn test \
  -Dtestomatio=tstmt_your_key \
  -Dtestomatio.shared.run="integration-tests" \
  -Dtestomatio.env="staging"
```

### Stakeholder Demo

```bash
# Public report for sharing with stakeholders
mvn test \
  -Dtestomatio=tstmt_your_key \
  -Dtestomatio.run.title="Demo for Product Team" \
  -Dtestomatio.publish=1
```

---

## What You'll See

When your tests start running you'll see helpful output like this:

![console img](./img/console.png)

**You get two types of links:**

- **Private Link**: Full access on Testomat.io platform (for your team)
- **Public Link**: Shareable read only view (only if you set `testomatio.publish=1`)

And the dashboard something like this:

![Description](./img/platform.png)

---

## Advanced Customization

The TestomatHook interface allows you to customize reporting by implementing hooks for the listeners' lifecycle methods.
Each hook corresponds to a specific test lifecycle event. Override only the methods you need—all hook methods have default empty implementations.
External API calls, logging, artifact uploads and any other custom logic can be added to the hooks.
Hooks with the *BeforeExecution suffix are executed before the listener's default logic, while hooks with the *AfterExecution suffix are executed after it. They extend the default behavior and do not replace it.

Example:

```java
import io.testomat.testng.listener.TestomatHook;
import org.testng.ITestResult;

public class CustomHook implements TestomatHook {

    @Override
    public void onTestFailureHookBeforeExecution(ITestResult result) {
        // Your custom logic
    }
}
```

Register your implementation via Java ServiceLoader by creating the following file in the resources directory:
```
META-INF/services/io.testomat.junit.listener.TestomatHook
```

with the fully qualified name of your implementation:

   ```properties
    com.yourcompany.yourproject.CustomListener
   ```

### JUnit, TestNG

1. Complete the Simple Setup first
2. Create a new class that extends JunitListener or TestNgListener based on your needs.
    Implement protected methods from the library listener and add custom logic to them.

3. Create the `services` directory:

   ```
      src/main/resources/META-INF/services/
   ```

4. Create the right configuration file:
    
    | Framework    | Create this file:                           |
    |--------------|---------------------------------------------|
    | **JUnit 5**  | `org.junit.jupiter.api.extension.Extension` |
    | **TestNG**   | `org.testng.ITestNGListener`                |

5. Add your custom class path to the file:

   ```properties
    com.yourcompany.yourproject.CustomListener
   ```
### Cucumber

1. Complete the Simple Setup first
2. Create a new class that extends CucumberListener.
   Implement protected methods from the library listener and add custom logic to them.
3. Add `com.yourcompany.yourproject.YOUR_CUSTOM_LISTENER` as @ConfigurationParameter value to your TestRunner class.
   Like this:

```java
    @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, com.yourcompany.yourproject.YOUR_CUSTOM_LISTENER")
```

### Karate

1. Create your custom karate hook that implements method of RuntimeHook `public class MyHook implements RuntimeHook {}`
2. Implement and override necessary methods
3. Register the hook using a factory

```java
   Runner.path("classpath:karateTests")
      .hookFactory(KarateHookFactory.create(MyHook::new))
      .outputCucumberJson(true)
      .outputJunitXml(true)
      .parallel(4);
```

4. You can register multiple hooks by passing multiple factories

```java
    Runner.path("classpath:karateTests")
      .hookFactory(KarateHookFactory.create(
            MyHook::new,
            AnotherHook::new,
            CustomHook::new))
      .outputCucumberJson(true)
      .outputJunitXml(true)
      .parallel(4);
```

### Karate 2

Karate 2 uses the event-based `RunListener` API instead of `RuntimeHook`.

1. Create your custom listener that implements `io.karatelabs.core.RunListener`
2. Register it (and the Testomat listener) via `listenerFactory`

```java
   Runner.path("classpath:karateTests")
      .listenerFactory(KarateHookFactory.create(MyListener::new))
      .outputCucumberJson(true)
      .outputJunitXml(true)
      .parallel(4);
```

---

## Testomat Allure Adapter

Testomat Allure Reporter is a Java integration library that bridges Allure reporting with Testomat.io test management system.

The library automatically captures test metadata, titles, steps and attachments from Allure and sends them to Testomat.io providing seamless synchronization between test execution and test management.

Key features:
- Automatic test title synchronization
- Allure step reporting
- Attachment upload support
- JUnit and TestNG integration
- Minimal configuration required

To enable Testomat Allure integration add the following dependency:
```xml
<dependencies>
    <dependency>
        <groupId>io.testomat</groupId>
        <artifactId>testomat-allure-adapter</artifactId>
        <version>${testomat-allure-adapter-version}</version>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.2.2</version>
            <configuration>
                <argLine>
                    -javaagent:"${settings.localRepository}/org/aspectj/aspectjweaver/1.9.24/aspectjweaver-1.9.24.jar"
                </argLine>
            </configuration>
        </plugin>
    </plugins>
</build>
```

## Troubleshooting

### Tests not appearing in Testomat.io?

1. **Check your API key** - it should start with `tstmt_` and be related to the project you're looking at.
2. **Verify internet connection** - the reporter needs to reach `app.testomat.io`
3. **Enable auto-creation** - add `-Dtestomatio.create=true` to create missing tests

### Framework not detected?

1. **JUnit 5**: Make sure `junit-platform.properties` exists with autodetection enabled
2. **Cucumber**: Verify the listener is in your `@CucumberOptions` plugins
3. **TestNG**: Should work automatically if nothing is overridden - check your TestNG version (need 7.x)
4. **Karate**: Verify that the KarateHookFactory is installed `.hookFactory(KarateHookFactory.create())`

---

### Nothing helps?

1. Create an issue. We'll fix it!

## Support

If you find this project useful:

- Star the repository
- Report issues
- Suggest improvements
- Share feedback

We appreciate your support.