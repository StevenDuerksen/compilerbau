package de.compilerbau.main;

import de.compilerbau.main.old.parser.CStmt;

public record Resolution(CStmt decl, int depth) {}
