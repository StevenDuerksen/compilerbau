package de.compilerbau.main;

import de.compilerbau.main.old.parser.CExpr;

import java.util.HashMap;
import java.util.Map;

public class CInterpreterVar extends CInterpreterExpr {

    protected final Map<String, Value> env = new HashMap<>();

    @Override
    public CInterpreter.Value eval(CExpr expr) {
        return switch (expr) {

            case CExpr.VarCExpr(var id) -> {
                Value v = env.get(id);
                if (v == null) throw new RuntimeException("unbekannte Variable: " + id);
                yield v;
            }


            default -> super.eval(expr);
        };
    }
}
