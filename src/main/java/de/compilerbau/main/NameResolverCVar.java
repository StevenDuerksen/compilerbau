package de.compilerbau.main;

import java.util.List;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;

public class NameResolverCVar {

    protected SemaInfo sema;
    protected Scope scope;

    public SemaInfo resolve(List<CStmt> stmts, SemaInfo semaInfo) {

        sema = semaInfo;
        scope = sema.globalScope;

        stmts.forEach(this::resolve);

        return sema;
    }

    protected void resolve(CStmt stmt) {

    }

    protected void resolve(CExpr expr) {

    }
}