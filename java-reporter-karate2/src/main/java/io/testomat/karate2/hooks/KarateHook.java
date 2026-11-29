package io.testomat.karate2.hooks;

import static java.util.Objects.isNull;

import io.karatelabs.core.RunEvent;
import io.karatelabs.core.RunEventType;
import io.karatelabs.core.RunListener;
import io.karatelabs.core.ScenarioRunEvent;
import io.karatelabs.core.ScenarioRuntime;
import io.karatelabs.core.StepResult;
import io.karatelabs.core.StepRunEvent;
import io.karatelabs.gherkin.Step;
import io.karatelabs.gherkin.Tag;
import io.testomat.core.exception.ReportTestResultException;
import io.testomat.core.model.TestResult;
import io.testomat.core.runmanager.GlobalRunManager;
import io.testomat.core.step.StepLifecycle;
import io.testomat.core.step.StepStatus;
import io.testomat.core.step.StepTimer;
import io.testomat.core.step.TestStep;
import io.testomat.karate2.adapter.CustomKarateEngineAdapter;
import io.testomat.karate2.adapter.KarateEngineAdapter;
import io.testomat.karate2.constructor.KarateTestResultConstructor;
import io.testomat.karate2.exception.KarateHookException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runtime listener for integrating Karate test execution with Testomat.io.
 * Reports Karate test execution results to the Testomat.io platform.
 */
public class KarateHook implements RunListener {

    private static final Logger log = LoggerFactory.getLogger(KarateHook.class);

    private static final String LOG_NEXT_STEP = "log_next_step";
    private static final String LOG_NEXT_STEP_TITLE = "log_next_step_title";
    private static final String LOG_STEPS = "LogSteps";

    private final KarateTestResultConstructor resultConstructor;
    private final FacadeFunctionsHandler functionsHandler;
    private final GlobalRunManager runManager;
    private final KarateEngineAdapter engine;

    private volatile boolean initializationAttempted;

    public KarateHook(
            KarateTestResultConstructor resultConstructor,
            FacadeFunctionsHandler functionsHandler,
            GlobalRunManager runManager,
            KarateEngineAdapter engine
    ) {
        this.resultConstructor = resultConstructor;
        this.functionsHandler = functionsHandler;
        this.runManager = runManager;
        this.engine = engine;
    }

    /**
     * Creates a new Karate hook with default dependencies.
     */
    public KarateHook() {
        this(
            new KarateTestResultConstructor(),
            new FacadeFunctionsHandler(),
                GlobalRunManager.getInstance(),
            new CustomKarateEngineAdapter()
        );
    }

    @Override
    public boolean onEvent(RunEvent event) {
        RunEventType type = event.getType();
        switch (type) {
            case SUITE_ENTER:
                beforeSuite();
                break;
            case SUITE_EXIT:
                afterSuite();
                break;
            case SCENARIO_EXIT:
                afterScenario(((ScenarioRunEvent) event).source());
                break;
            case STEP_ENTER:
                StepRunEvent stepEnter = (StepRunEvent) event;
                return beforeStep(stepEnter.step(), stepEnter.scenarioRuntime());
            case STEP_EXIT:
                StepRunEvent stepExit = (StepRunEvent) event;
                afterStep(stepExit.result(), stepExit.scenarioRuntime());
                break;
            default:
                break;
        }
        return true;
    }

    public void beforeSuite() {
        runManager.incrementSuiteCounter();
    }

    public boolean beforeStep(Step step, ScenarioRuntime sr) {
        boolean isMarked = Boolean.TRUE.equals(engine.getVariable(LOG_NEXT_STEP));

        boolean isDslStep = switch (step.getPrefix() == null ? "" : step.getPrefix()) {
            case "Given", "When", "Then", "And", "But" -> true;
            default -> false;
        };

        boolean logAllSteps = isDslStep && hasTag(sr, LOG_STEPS);

        if (logAllSteps || isMarked) {
            StepLifecycle.start(new TestStep());
            engine.setVariable(LOG_NEXT_STEP, false);
            String stepId = stepId(step);
            StepTimer.start(stepId);
        }
        return true;
    }

    public void afterStep(StepResult result, ScenarioRuntime sr) {
        Step step = result.getStep();
        String stepId = stepId(step);
        long durationMillis = StepTimer.stop(stepId);

        if (durationMillis != -1) {
            String stepName = step.getText();
            Object title = engine.getVariable(LOG_NEXT_STEP_TITLE);

            if (title != null) {
                stepName = title.toString();
                engine.setVariable(LOG_NEXT_STEP_TITLE, null);
            }

            TestStep testStep = StepLifecycle.current();
            testStep.setCategory("user");
            testStep.setStepTitle(stepName);
            testStep.setDuration(durationMillis);

            applyStatus(testStep, result);

            StepLifecycle.finish();

            log.debug("Step '{}' completed in {} ms", stepName, durationMillis);
        }
    }

    public void afterScenario(ScenarioRuntime sr) {
        // Karate 2 delivers SUITE_ENTER / SUITE_EXIT only to global listeners, not to
        // listener-factory (per-thread) listeners, so the run must be initialized lazily.
        ensureRunInitialized();

        if (!runManager.isActive()) {
            return;
        }

        if (isNull(sr)) {
            throw new KarateHookException("Karate hook the scenario runtime is null");
        }

        try {
            TestResult result = resultConstructor.constructTestRunResult(sr);
            runManager.reportTest(result);
        } catch (Exception e) {
            String testName = sr.getScenario().getName();
            throw new ReportTestResultException(
                String.format("Failed to report test result for: %s", testName),
                e);
        } finally {
            afterEach(sr);
        }
    }

    public void afterSuite() {
        runManager.decrementSuiteCounter();
    }

    /**
     * Called after each Karate test case execution, similar to
     * {@code @AfterEach} in JUnit or {@code @AfterMethod} in TestNG.
     * <p>
     * Override this method to add custom post-test logic.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished test case
     */
    protected void afterEach(ScenarioRuntime sr) {
        functionsHandler.handleFacadeFunctions(sr);
    }

    private void ensureRunInitialized() {
        if (!initializationAttempted) {
            initializationAttempted = true;
            runManager.initializeIfNeeded();
        }
    }

    private void applyStatus(TestStep testStep, StepResult result) {
        StepResult.Status status = result.getStatus();
        if (status == null) {
            testStep.setStatus(StepStatus.none);
            return;
        }
        switch (status) {
            case FAILED:
                testStep.setStatus(StepStatus.failed);
                Throwable error = result.getError();
                if (error != null) {
                    testStep.setLog(error.getMessage());
                }
                break;
            case PASSED:
                testStep.setStatus(StepStatus.passed);
                break;
            default:
                testStep.setStatus(StepStatus.none);
                break;
        }
    }

    private boolean hasTag(ScenarioRuntime sr, String tagName) {
        List<Tag> tags = sr.getScenario().getTagsEffective();
        if (tags == null) {
            return false;
        }
        return tags.stream()
            .anyMatch(tag -> tagName.equals(tag.getText()));
    }

    private String stepId(Step step) {
        return Thread.currentThread().getId() + ":" + System.identityHashCode(step);
    }
}
