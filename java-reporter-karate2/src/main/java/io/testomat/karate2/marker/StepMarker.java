package io.testomat.karate2.marker;

import io.karatelabs.core.ScenarioRuntime;

public final class StepMarker {

    private static final String LOG_NEXT_STEP = "log_next_step";
    private static final String LOG_NEXT_STEP_TITLE = "log_next_step_title";

    private StepMarker() {

    }

    public static void mark() {
        ScenarioRuntime runtime = ScenarioRuntime.currentOrNull();
        if (runtime != null) {
            runtime.setVariable(LOG_NEXT_STEP, true);
        }
    }

    public static void mark(String title) {
        ScenarioRuntime runtime = ScenarioRuntime.currentOrNull();
        if (runtime != null) {
            runtime.setVariable(LOG_NEXT_STEP, true);
            runtime.setVariable(LOG_NEXT_STEP_TITLE, title);
        }
    }
}
