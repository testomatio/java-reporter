package io.testomat.karate2.hooks;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.karatelabs.core.ScenarioRuntime;
import io.karatelabs.core.StepResult;
import io.karatelabs.gherkin.Scenario;
import io.karatelabs.gherkin.Step;
import io.karatelabs.gherkin.Tag;
import io.testomat.core.exception.ReportTestResultException;
import io.testomat.core.model.TestResult;
import io.testomat.core.runmanager.GlobalRunManager;
import io.testomat.core.step.StepLifecycle;
import io.testomat.core.step.StepStatus;
import io.testomat.core.step.StepTimer;
import io.testomat.core.step.TestStep;
import io.testomat.karate2.adapter.KarateEngineAdapter;
import io.testomat.karate2.constructor.KarateTestResultConstructor;
import io.testomat.karate2.exception.KarateHookException;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

class KarateHookTest {

    KarateTestResultConstructor constructor = mock(KarateTestResultConstructor.class);
    FacadeFunctionsHandler functionsHandler = mock(FacadeFunctionsHandler.class);
    GlobalRunManager runManager = mock(GlobalRunManager.class);
    KarateEngineAdapter engine = mock(KarateEngineAdapter.class);

    ScenarioRuntime sr = mock(ScenarioRuntime.class);
    TestResult testResult = mock(TestResult.class);

    KarateHook hook;

    @BeforeEach
    void setUp() {
        hook = new KarateHook(constructor, functionsHandler, runManager, engine);
    }

    @AfterEach
    void cleanup() {
        StepLifecycle.reset();
    }

    @Test
    void shouldIncrementSuiteCounter() {
        hook.beforeSuite();

        verify(runManager).incrementSuiteCounter();
    }

    @Test
    void shouldDecrementSuiteCounter() {
        hook.afterSuite();

        verify(runManager).decrementSuiteCounter();
    }

    @Test
    void shouldDoNothingIfRunIsNotActive() {
        when(runManager.isActive()).thenReturn(false);

        hook.afterScenario(sr);

        verify(runManager).initializeIfNeeded();
        verifyNoInteractions(constructor, functionsHandler);
    }

    @Test
    void shouldReportResultAndCallAfterEach() {
        when(runManager.isActive()).thenReturn(true);
        when(constructor.constructTestRunResult(sr)).thenReturn(testResult);

        hook.afterScenario(sr);

        verify(runManager).initializeIfNeeded();
        verify(runManager).reportTest(testResult);
        verify(functionsHandler).handleFacadeFunctions(sr);
    }

    @Test
    void shouldInitializeRunOnlyOnce() {
        when(runManager.isActive()).thenReturn(true);
        when(constructor.constructTestRunResult(sr)).thenReturn(testResult);

        hook.afterScenario(sr);
        hook.afterScenario(sr);

        verify(runManager, times(1)).initializeIfNeeded();
    }

    @Test
    void shouldThrowIfScenarioRuntimeIsNull() {
        when(runManager.isActive()).thenReturn(true);

        assertThatThrownBy(() -> hook.afterScenario(null))
            .isInstanceOf(KarateHookException.class)
            .hasMessageContaining("scenario runtime is null");
    }

    @Test
    void shouldWrapExceptionWhenReportFails() {
        when(runManager.isActive()).thenReturn(true);
        when(constructor.constructTestRunResult(sr))
            .thenThrow(new RuntimeException("exception"));

        Scenario scenario = mock(Scenario.class);
        when(scenario.getName()).thenReturn("Karate Test");
        when(sr.getScenario()).thenReturn(scenario);

        assertThatThrownBy(() -> hook.afterScenario(sr))
            .isInstanceOf(ReportTestResultException.class)
            .hasMessageContaining("Karate Test");

        verify(functionsHandler).handleFacadeFunctions(sr);
    }

    @Test
    void shouldStartTimerWhenLogNextStepIsTrue() {
        Step step = mock(Step.class);
        when(step.getPrefix()).thenReturn("Given");
        when(engine.getVariable("log_next_step")).thenReturn(true);
        mockTags(sr, Collections.emptyList());

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            boolean result = hook.beforeStep(step, sr);

            assertTrue(result);

            verify(engine).setVariable("log_next_step", false);
            timer.verify(() -> StepTimer.start(any()));
        }
    }

    @Test
    void shouldStartTimerWhenLogStepsTagPresent() {
        Step step = mock(Step.class);
        when(step.getPrefix()).thenReturn("When");
        when(engine.getVariable("log_next_step")).thenReturn(false);
        mockTags(sr, List.of(new Tag(1, "@LogSteps")));

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            hook.beforeStep(step, sr);

            verify(engine).setVariable("log_next_step", false);
            timer.verify(() -> StepTimer.start(any()));
        }
    }

    @Test
    void shouldNotStartTimerWhenStepIsNotDslAndNoFlags() {
        Step step = mock(Step.class);
        when(step.getPrefix()).thenReturn("*");

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            boolean result = hook.beforeStep(step, sr);

            assertTrue(result);
            timer.verifyNoInteractions();
        }
    }

    @Test
    void shouldSkipStepIfTimerNotStarted() {
        StepResult result = mock(StepResult.class);
        Step step = mock(Step.class);
        when(result.getStep()).thenReturn(step);

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            timer.when(() -> StepTimer.stop(any())).thenReturn(-1L);

            hook.afterStep(result, sr);

            timer.verify(() -> StepTimer.stop(any()));
        }
    }

    @Test
    void shouldStorePassedStepWhenTimerStopped() {
        StepResult result = mock(StepResult.class);
        Step step = mock(Step.class);
        when(result.getStep()).thenReturn(step);
        when(result.getStatus()).thenReturn(StepResult.Status.PASSED);
        when(step.getText()).thenReturn("Some step");

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            TestStep testStep = new TestStep();
            StepLifecycle.start(testStep);
            timer.when(() -> StepTimer.stop(Mockito.anyString()))
                .thenReturn(100L);

            hook.afterStep(result, sr);

            TestStep finished = StepLifecycle.lastFinished();

            assertEquals("Some step", finished.getStepTitle());
            assertEquals(100L, finished.getDuration());
            assertEquals("user", finished.getCategory());
            assertEquals(StepStatus.passed, finished.getStatus());
        }
    }

    @Test
    void shouldStoreFailedStepWithErrorLogWhenTimerStopped() {
        StepResult result = mock(StepResult.class);
        Step step = mock(Step.class);
        when(result.getStep()).thenReturn(step);
        when(result.getStatus()).thenReturn(StepResult.Status.FAILED);
        when(result.getError()).thenReturn(new RuntimeException("boom"));
        when(step.getText()).thenReturn("Failing step");

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            StepLifecycle.start(new TestStep());
            timer.when(() -> StepTimer.stop(Mockito.anyString()))
                .thenReturn(10L);

            hook.afterStep(result, sr);

            TestStep finished = StepLifecycle.lastFinished();

            assertEquals("Failing step", finished.getStepTitle());
            assertEquals(StepStatus.failed, finished.getStatus());
            assertEquals("boom", finished.getLog());
        }
    }

    @Test
    void shouldUseCustomStepTitle() {
        StepResult result = mock(StepResult.class);
        Step step = mock(Step.class);
        when(result.getStep()).thenReturn(step);
        when(result.getStatus()).thenReturn(StepResult.Status.PASSED);
        when(step.getText()).thenReturn("Original");
        when(engine.getVariable("log_next_step_title")).thenReturn("Custom title");

        try (MockedStatic<StepTimer> timer = mockStatic(StepTimer.class)) {
            StepLifecycle.start(new TestStep());
            timer.when(() -> StepTimer.stop(Mockito.anyString()))
                .thenReturn(50L);

            hook.afterStep(result, sr);

            TestStep finished = StepLifecycle.lastFinished();

            assertEquals("Custom title", finished.getStepTitle());
            assertEquals(50L, finished.getDuration());
            assertEquals("user", finished.getCategory());
            assertEquals(StepStatus.passed, finished.getStatus());

            verify(engine).setVariable("log_next_step_title", null);
        }
    }

    private void mockTags(ScenarioRuntime runtime, List<Tag> tags) {
        Scenario scenario = mock(Scenario.class);
        when(scenario.getTagsEffective()).thenReturn(tags);
        when(runtime.getScenario()).thenReturn(scenario);
    }
}
