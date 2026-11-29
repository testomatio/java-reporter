package io.testomat.karate2.adapter;

import io.karatelabs.core.ScenarioRuntime;

public class CustomKarateEngineAdapter implements KarateEngineAdapter {

    @Override
    public Object getVariable(String name) {
        ScenarioRuntime runtime = ScenarioRuntime.currentOrNull();
        return runtime != null ? runtime.getVariable(name) : null;
    }

    @Override
    public void setVariable(String name, Object value) {
        ScenarioRuntime runtime = ScenarioRuntime.currentOrNull();
        if (runtime != null) {
            runtime.setVariable(name, value);
        }
    }
}
