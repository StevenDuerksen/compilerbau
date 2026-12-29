package de.compilerbau.main;

import static org.junit.jupiter.api.Assertions.*;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CExpr.*;
import org.junit.jupiter.api.Test;

/** Blatt 03: Interpreter einzeln testen (AST -> Wert). */
class InterpreterCintTest {

    /** Unterklassen (InterpreterCexprTest) tauschen hier den Interpreter aus. */
    protected CInterpreter interpreter() {
        return new CInterpreter();
    }

    protected int eval(CExpr expr) {
        return CInterpreter.Value.asInt(interpreter().eval(expr));
    }

    protected static CExpr i(int v) {
        return new CIntLiteral(v);
    }

    @Test
    void literal() {
        assertEquals(42, eval(i(42)));
    }

    @Test
    void addition() {
        assertEquals(3, eval(new AddCExpr(i(1), i(2))));
    }

    @Test
    void subtractionOperandOrder() {
        assertEquals(5, eval(new SubCExpr(i(7), i(2))));
        assertEquals(-5, eval(new SubCExpr(i(2), i(7))));
    }

    @Test
    void nested() {
        assertEquals(0, eval(new SubCExpr(new AddCExpr(i(1), i(2)), i(3)))); // ((1 + 2) - 3)
        assertEquals(2, eval(new SubCExpr(i(10), new AddCExpr(i(3), i(5))))); // (10 - (3 + 5))
    }
}
