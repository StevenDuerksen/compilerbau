package de.compilerbau.main;

import static de.compilerbau.main.old.parser.CType.Buildin.BOOL;
import static de.compilerbau.main.old.parser.CType.Buildin.INT;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;
import java.util.List;

public class TypeCheckerCIf {
    protected SemaInfo sema;

    public SemaInfo check(List<CStmt> stmts, SemaInfo semaInfo) {
        sema = semaInfo;

        stmts.forEach(this::check);

        return sema;
    }

    public void check(CStmt stmt) {
        switch (stmt) {
            case CStmt.ExprCStmt(var expr) -> check(expr);
            case CStmt.VarDeclCStmt(var type, var _, var init) ->
                    init.ifPresent(e -> expect(type, e));
            case CStmt.AssignCStmt(var target, var value) -> expect(check(target), value);
            case CStmt.BlockCStmt(var stmts) -> stmts.forEach(this::check);
            case CStmt.IfCStmt(var condition, var thenBranch, var elseBranch) -> {
                check(condition);
                check(thenBranch);
                check(elseBranch);
            }
            case CStmt.WhileCStmt(var condition, var body) -> {
                check(condition);
                check(body);
            }
            default -> throw new UnsupportedOperationException("Unsupported Statement: " + stmt);
        }
    }

    protected CType check(CExpr expr) {
        CType type =
                switch (expr) {
                    case CExpr.CIntLiteral _ -> INT;
                    case CExpr.BoolLiteral _ -> BOOL;
                    case CExpr.VarCExpr e -> ((CStmt.VarDeclCStmt) sema.decls.get(e).decl()).type();

                    case CExpr.AddCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield INT;
                    }

                    case CExpr.SubCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield INT;
                    }

                    case CExpr.MulCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield INT;
                    }

                    case CExpr.DivCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield INT;
                    }

                    case CExpr.NegCExpr(var e) -> expect(INT, e);

                    case CExpr.PosCExpr(var e) -> expect(INT, e);

                    case CExpr.LessThanCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield BOOL;
                    }

                    case CExpr.GreaterThanCExpr(var l, var r) -> {
                        expect(INT, l);
                        expect(INT, r);
                        yield BOOL;
                    }

                    case CExpr.EqualCExpr(var l, var r) -> {
                        expect(check(l), r);
                        yield BOOL;
                    }

                    case CExpr.NotEqualCExpr(var l, var r) -> {
                        expect(check(l), r);
                        yield BOOL;
                    }
                };
        sema.types.put(expr, type);
        return type;
    }

    public CType expect(CType expected, CExpr expr) {
        CType actual = check(expr);
        if (actual != expected) {
            String message = "erwartet " + expected.name() + ", bekommen " + actual.name();
            throw new RuntimeException("Typfehler: " + message + " in " + expr);
        }
        return actual;
    }
}
