package de.compilerbau.main;

import de.compilerbau.main.old.parser.CStmt;

/** Wo ist die Variable deklariert, und wie viele Scopes liegt das zurück? */
public record Resolution(CStmt decl, int depth) {}
