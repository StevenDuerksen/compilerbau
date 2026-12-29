package de.compilerbau.main.old.parser;

public interface CType {
    String name();

    enum Buildin implements CType {
        INT,
        BOOL
    }
}
