package de.compilerbau.main;

import de.compilerbau.main.old.parser.CStmt;
import java.util.HashMap;
import java.util.Map;

public record Scope(Scope parent, Map<String, CStmt> symbols) {

    public Scope() {
        this(null);
    }

    public Scope(Scope parent) {
        this(parent, new HashMap<>());
    }

    public void bind(String name, CStmt symbol) {

        if (symbols.containsKey(name)) {
            throw new RuntimeException("Name bereits definiert: " + name);
        }

        symbols.put(name, symbol);
    }

    public Resolution resolve(String name) {
        return resolve(name, 0);
    }

    private Resolution resolve(String name, int depth) {

        if (symbols.containsKey(name)) {
            return new Resolution(symbols.get(name), depth);
        }

        if (parent != null) {
            return parent.resolve(name, depth + 1);
        }

        throw new RuntimeException("Unbekannte Variable: " + name);
    }
}
