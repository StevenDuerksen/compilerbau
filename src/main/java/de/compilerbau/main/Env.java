package de.compilerbau.main;

import de.compilerbau.main.CInterpreter.Value;
import java.util.HashMap;
import java.util.Map;

public record Env(Env parent, Map<String, Value> values) {

    public Env() {
        this(null);
    }

    public Env(Env parent) {
        this(parent, new HashMap<>());
    }

    public void define(String name, Value value) {
        values.put(name, value);
    }

    public Value get(String name, int depth) {
        Env env = envAtDepth(depth);
        return env.values.get(name);
    }

    public void assign(String name, Value value, int depth) {
        Env env = envAtDepth(depth);
        env.values.put(name, value);
    }

    private Env envAtDepth(int depth) {
        if (depth == 0) {
            return this;
        }

        return parent.envAtDepth(depth - 1);
    }
}
