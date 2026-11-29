package io.testomat.karate2.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.karatelabs.core.ScenarioRuntime;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class CustomKarateEngineAdapterTest {

    CustomKarateEngineAdapter adapter = new CustomKarateEngineAdapter();

    @Test
    void shouldReturnVariableValue() {
        ScenarioRuntime runtime = mock(ScenarioRuntime.class);
        when(runtime.getVariable("test")).thenReturn("value");

        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(runtime);

            assertEquals("value", adapter.getVariable("test"));
        }
    }

    @Test
    void shouldReturnNullWhenVariableMissing() {
        ScenarioRuntime runtime = mock(ScenarioRuntime.class);
        when(runtime.getVariable("missing")).thenReturn(null);

        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(runtime);

            assertNull(adapter.getVariable("missing"));
        }
    }

    @Test
    void shouldReturnNullWhenNoRuntime() {
        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(null);

            assertNull(adapter.getVariable("test"));
        }
    }

    @Test
    void shouldSetVariable() {
        ScenarioRuntime runtime = mock(ScenarioRuntime.class);

        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(runtime);

            adapter.setVariable("key", "value");

            verify(runtime).setVariable("key", "value");
        }
    }

    @Test
    void shouldNotSetVariableWhenNoRuntime() {
        try (MockedStatic<ScenarioRuntime> mocked = mockStatic(ScenarioRuntime.class)) {
            mocked.when(ScenarioRuntime::currentOrNull).thenReturn(null);

            adapter.setVariable("key", "value");
        }
    }
}
