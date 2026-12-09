package de.compilerbau.main;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;

import java.util.List;

public class NameResolverCvar {
    protected SemaInfo sema;
    protected Scope scope;

    /** entry point */
    public SemaInfo resolve(List<CStmt> stmts, SemaInfo semaInfo) {
        sema = semaInfo;
        scope = sema.globalScope;

        stmts.forEach(this::resolve);
        return sema;
    }

    // === Traversal ===

    protected void resolve(CStmt stmt) {
        sema.symbols.put(stmt, scope);

        switch (stmt) {
            case CStmt.ExprCStmt(var e) -> resolve(e);

            case CStmt.VarDeclCStmt(var name, var type, var init) -> {
                init.ifPresent(this::resolve); // rhs zuerst: init darf die neue Variable nicht sehen
                resolve(type);
                scope.bind(name, stmt);
            }

            case CStmt.BlockCStmt(var s) -> {
                beginScope();
                s.forEach(this::resolve);
                endScope();
            }
        }
    }

    protected void resolve(CExpr expr) {
        switch (expr) {
            case CExpr.CIntLiteral _ -> {} // nothing to do
            case CExpr.AddCExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
            case CExpr.SubCExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
            case CExpr.MulCExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
            case CExpr.DivCExpr(var l, var r) -> List.of(l, r).forEach(this::resolve);
            case CExpr.NegCExpr(var e) -> resolve(e);
            case CExpr.PosCExpr(var e) -> resolve(e);

            case CExpr.VarCExpr e -> sema.decls.put(e, scope.resolve(e.id()));
        }
    }

    protected void resolve(CType type) {} // nothing to do here

    // === Helper ===

    protected void beginScope() {
        scope = new Scope(scope);
    }

    protected void endScope() {
        if (scope.parent() == null) throw new RuntimeException("no parent scope available");
        scope = scope.parent();
    }
}
