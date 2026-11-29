package io.testomat.karate2.hooks;

import io.karatelabs.core.RunEvent;
import io.karatelabs.core.RunEventType;
import io.karatelabs.core.RunListener;
import java.util.List;

/**
 * A {@link RunListener} that delegates all Karate lifecycle events to an
 * internal {@link KarateHook} and a list of user-provided listeners.
 *
 * <p>The internal hook is invoked first for {@code *_ENTER} events and last
 * for {@code *_EXIT} events. Boolean results are aggregated using logical
 * OR.</p>
 *
 * <p>Instances are created per execution thread and are safe for parallel
 * execution.</p>
 */
public final class DelegatingHook implements RunListener {

    private final KarateHook karateHook;
    private final List<RunListener> customListeners;

    public DelegatingHook(KarateHook karateHook, List<RunListener> customListeners) {
        this.karateHook = karateHook;
        this.customListeners = customListeners;
    }

    KarateHook getKarateHook() {
        return karateHook;
    }

    List<RunListener> getCustomListeners() {
        return customListeners;
    }

    @Override
    public boolean onEvent(RunEvent event) {
        if (isEnter(event.getType())) {
            boolean result = karateHook.onEvent(event);
            for (RunListener listener : customListeners) {
                result |= listener.onEvent(event);
            }
            return result;
        }

        for (RunListener listener : customListeners) {
            listener.onEvent(event);
        }
        return karateHook.onEvent(event);
    }

    private static boolean isEnter(RunEventType type) {
        switch (type) {
            case SUITE_ENTER:
            case FEATURE_ENTER:
            case OUTLINE_ENTER:
            case SCENARIO_ENTER:
            case STEP_ENTER:
            case HTTP_ENTER:
                return true;
            default:
                return false;
        }
    }
}
