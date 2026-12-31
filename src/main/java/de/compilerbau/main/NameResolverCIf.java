package de.compilerbau.main;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;

import java.util.List;

public class NameResolverCIf extends NameResolverCVar {

    @Override
    protected void resolve(CStmt stmt) {
        sema.symbols.put(stmt,scope);

        switch (stmt) {
            case CStmt.IfCStmt(var condition, var thenBranch, var elseBranch) -> {
                resolve(condition);
                resolve(thenBranch);
                resolve(elseBranch);
            }

            case CStmt.WhileCStmt(var condition, var body) -> {
                resolve(condition);
                resolve(body);
            }

            default -> super.resolve(stmt);
        }
    }

    @Override
    protected void resolve(CExpr expr) {
        switch (expr) {
            case CExpr.BoolLiteral _ -> {}

            case CExpr.LessThanCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.GreaterThanCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.EqualCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            case CExpr.NotEqualCExpr(var l, var r) -> {
                resolve(l);
                resolve(r);
            }

            default -> super.resolve(expr);
        }
    }
}
