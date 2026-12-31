package de.compilerbau.main;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import java.util.List;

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
        sema.symbols.put(stmt, scope);
        switch (stmt) {
            case CStmt.VarDeclCStmt(var _, var name, var init) -> {
                init.ifPresent(this::resolve);
                scope.bind(name, stmt);
            }
            case CStmt.AssignCStmt(var target, var value) -> {
                resolve(target);
                resolve(value);
            }
            case CStmt.BlockCStmt(var stmts) -> {
                scope = new Scope(scope);
                stmts.forEach(this::resolve);
                scope = scope.parent();
            }
            case CStmt.ExprCStmt(var expr) -> {
                resolve(expr);
            }
            default -> throw new UnsupportedOperationException(
                "Unbekanntes Statement: " + stmt);
        }
    }

    protected void resolve(CExpr expr) {

        switch (expr) {
            case CExpr.CIntLiteral _ -> {}

            case CExpr.AddCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.SubCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.MulCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.DivCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.NegCExpr(var e) -> resolve(e);

            case CExpr.PosCExpr(var e) -> resolve(e);

            case CExpr.VarCExpr e -> {
                var res = scope.resolve(e.id());
                sema.decls.put(e, res);
            }
            default -> throw new UnsupportedOperationException(
                "Unbekannte Expression" + expr);
        }
    }
}
