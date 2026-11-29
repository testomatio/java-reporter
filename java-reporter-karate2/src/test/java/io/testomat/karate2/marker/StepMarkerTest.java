package io.testomat.karate2.marker;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import io.karatelabs.core.ScenarioRuntime;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class StepMarkerTest {

    private static final String LOG_NEXT_STEP = "log_next_step";
    private static final String LOG_NEXT_STEP_TITLE = "log_next_step_title";
    private static final String MY_STEP = "My step";
    private static final String TITLE = "title";

    @Test
    void shouldMarkNextStep() {
        ScenarioRuntime runtime = mock(ScenarioRuntime.class);

        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(runtime);

            StepMarker.mark();

            verify(runtime).setVariable(LOG_NEXT_STEP, true);
            verifyNoMoreInteractions(runtime);
        }
    }

    @Test
    void shouldMarkNextStepWithTitle() {
        ScenarioRuntime runtime = mock(ScenarioRuntime.class);

        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(runtime);

            StepMarker.mark(MY_STEP);

            verify(runtime).setVariable(LOG_NEXT_STEP, true);
            verify(runtime).setVariable(LOG_NEXT_STEP_TITLE, MY_STEP);
            verifyNoMoreInteractions(runtime);
        }
    }

    @Test
    void shouldDoNothingIfRuntimeIsNull() {
        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(null);

            StepMarker.mark();
            StepMarker.mark(TITLE);

            mocked.verify(ScenarioRuntime::currentOrNull, times(2));
        }
    }
}
