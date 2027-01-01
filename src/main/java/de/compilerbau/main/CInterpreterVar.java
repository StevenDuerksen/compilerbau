package de.compilerbau.main;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;
import java.util.List;

public class CInterpreterVar extends CInterpreterExpr {

    public record UnitVal() implements Value {}

    protected SemaInfo sema;
    protected Env env;
    protected Value last;

    public Value interpret(List<CStmt> stmts, SemaInfo semaInfo) {
        sema = semaInfo;
        env = sema.globalEnv;
        last = new UnitVal();

        stmts.forEach(this::exec);

        return last;
    }

    protected void exec(CStmt stmt) {
        switch (stmt) {
            case CStmt.ExprCStmt(var expr) -> {
                last = eval(expr);
            }
            case CStmt.VarDeclCStmt(var type, var name, var init) -> {
                env.define(name, init.map(this::eval).orElse(defaultFor(type)));
            }
            case CStmt.AssignCStmt(var target, var value) -> {
                env.assign(target.id(), eval(value), sema.decls.get(target).depth());
            }
            case CStmt.BlockCStmt(var stmts) -> {
                env = new Env(env);
                try {
                    stmts.forEach(this::exec);
                } finally {
                    env = env.parent();
                }
            }
            default -> throw new UnsupportedOperationException("Unbekanntes Statement: " + stmt);
        }
    }

    @Override
    public CInterpreter.Value eval(CExpr expr) {
        return switch (expr) {
            case CExpr.VarCExpr(var id) -> env.get(id, sema.decls.get(expr).depth());

            default -> super.eval(expr);
        };
    }

    protected CInterpreter.Value defaultFor(CType type) {
        if (type == CType.Buildin.INT) {
            return new IntVal(0);
        }

        throw new UnsupportedOperationException("Unkown Type" + type.name());
    }
}
