package de.compilerbau.main;

import static de.compilerbau.main.old.parser.CType.Buildin.BOOL;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;

public class CInterpreterIf extends CInterpreterVar {

    public record BoolVal(boolean v) implements Value {}

    @Override
    protected Value defaultFor(CType type) {
        if (type == BOOL) {
            return new BoolVal(false);
        }

        return super.defaultFor(type);
    }

    protected boolean isTruthy(Value v) {
        return switch (v) {
            case IntVal val -> val.v() != 0;
            case BoolVal val -> val.v();
            default -> true;
        };
    }

    @Override
    protected void exec(CStmt stmt) {
        switch (stmt) {
            case CStmt.IfCStmt(var condition, var thenBranch, var elseBranch) -> {
                exec(isTruthy(eval(condition)) ? thenBranch : elseBranch);
            }

            case CStmt.WhileCStmt(var condition, var body) -> {
                while (isTruthy(eval(condition))) {
                    exec(body);
                }
            }

            default -> super.exec(stmt);
        }
    }

    @Override
    public Value eval(CExpr expr) {
        return switch (expr) {
            case CExpr.BoolLiteral(var v) -> new BoolVal(v);

            case CExpr.LessThanCExpr(var l, var r) ->
                    new BoolVal(Value.asInt(eval(l)) < Value.asInt(eval(r)));

            case CExpr.GreaterThanCExpr(var l, var r) ->
                    new BoolVal(Value.asInt(eval(l)) > Value.asInt(eval(r)));

            case CExpr.EqualCExpr(var l, var r) -> new BoolVal(eval(l).equals(eval(r)));

            case CExpr.NotEqualCExpr(var l, var r) -> new BoolVal(!eval(l).equals(eval(r)));

            default -> super.eval(expr);
        };
    }
}
