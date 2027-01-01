package de.compilerbau.main;

import java.util.IdentityHashMap;
import java.util.Map;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;

public class SemaInfo {

    public Scope globalScope = new Scope();

    public Map<CStmt, Scope> symbols = new IdentityHashMap<>();

    public Map<CExpr, Resolution> decls = new IdentityHashMap<>();

    public Env globalEnv = new Env();

    public Map<CExpr, CType> types = new IdentityHashMap<>();
}
