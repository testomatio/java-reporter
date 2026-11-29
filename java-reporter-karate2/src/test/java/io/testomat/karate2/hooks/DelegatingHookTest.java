package io.testomat.karate2.hooks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.karatelabs.core.RunEvent;
import io.karatelabs.core.RunEventType;
import io.karatelabs.core.RunListener;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DelegatingHookTest {

    @Mock
    KarateHook karateHook;

    @Mock
    RunListener customListener1;

    @Mock
    RunListener customListener2;

    DelegatingHook delegatingHook;

    @BeforeEach
    void setUp() {
        delegatingHook = new DelegatingHook(
            karateHook,
            List.of(customListener1, customListener2)
        );
    }

    @Test
    void enterEventCallsKarateFirstThenCustomListenersAndAggregatesResult() {
        RunEvent event = eventOfType(RunEventType.STEP_ENTER);
        when(karateHook.onEvent(event)).thenReturn(false);
        when(customListener1.onEvent(event)).thenReturn(false);
        when(customListener2.onEvent(event)).thenReturn(true);

        boolean result = delegatingHook.onEvent(event);

        assertThat(result).isTrue();

        InOrder inOrder = inOrder(karateHook, customListener1, customListener2);
        inOrder.verify(karateHook).onEvent(event);
        inOrder.verify(customListener1).onEvent(event);
        inOrder.verify(customListener2).onEvent(event);
    }

    @Test
    void enterEventReturnsFalseWhenAllListenersReturnFalse() {
        RunEvent event = eventOfType(RunEventType.SUITE_ENTER);
        when(karateHook.onEvent(event)).thenReturn(false);
        when(customListener1.onEvent(event)).thenReturn(false);
        when(customListener2.onEvent(event)).thenReturn(false);

        boolean result = delegatingHook.onEvent(event);

        assertThat(result).isFalse();
    }

    @Test
    void exitEventCallsCustomListenersFirstThenKarate() {
        RunEvent event = eventOfType(RunEventType.SCENARIO_EXIT);
        when(karateHook.onEvent(event)).thenReturn(true);

        boolean result = delegatingHook.onEvent(event);

        assertThat(result).isTrue();

        InOrder inOrder = inOrder(customListener1, customListener2, karateHook);
        inOrder.verify(customListener1).onEvent(event);
        inOrder.verify(customListener2).onEvent(event);
        inOrder.verify(karateHook).onEvent(event);
    }

    @Test
    void exitEventReturnsKarateResult() {
        RunEvent event = eventOfType(RunEventType.SUITE_EXIT);
        when(karateHook.onEvent(event)).thenReturn(false);

        boolean result = delegatingHook.onEvent(event);

        assertThat(result).isFalse();
    }

    @Test
    void stepExitEventCallsCustomListenersFirstThenKarate() {
        RunEvent event = eventOfType(RunEventType.STEP_EXIT);
        when(karateHook.onEvent(event)).thenReturn(true);

        delegatingHook.onEvent(event);

        InOrder inOrder = inOrder(customListener1, customListener2, karateHook);
        inOrder.verify(customListener1).onEvent(event);
        inOrder.verify(customListener2).onEvent(event);
        inOrder.verify(karateHook).onEvent(event);
    }

    @Test
    void httpEnterEventCallsKarateFirstThenCustomListeners() {
        RunEvent event = eventOfType(RunEventType.HTTP_ENTER);
        when(karateHook.onEvent(event)).thenReturn(true);

        boolean result = delegatingHook.onEvent(event);

        assertThat(result).isTrue();

        InOrder inOrder = inOrder(karateHook, customListener1, customListener2);
        inOrder.verify(karateHook).onEvent(event);
        inOrder.verify(customListener1).onEvent(event);
        inOrder.verify(customListener2).onEvent(event);
    }

    private RunEvent eventOfType(RunEventType type) {
        RunEvent event = mock(RunEvent.class);
        when(event.getType()).thenReturn(type);
        return event;
    }
}
