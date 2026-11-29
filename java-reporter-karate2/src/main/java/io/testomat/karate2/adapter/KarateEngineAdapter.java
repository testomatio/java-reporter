package io.testomat.karate2.adapter;

public interface KarateEngineAdapter {

    Object getVariable(String name);

    void setVariable(String name, Object value);
}
