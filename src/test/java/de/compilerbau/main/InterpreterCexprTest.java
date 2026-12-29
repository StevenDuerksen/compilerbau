package de.compilerbau.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.compilerbau.main.CExpr.AddCExpr;
import de.compilerbau.main.CExpr.DivCExpr;
import de.compilerbau.main.CExpr.MulCExpr;
import de.compilerbau.main.CExpr.NegCExpr;
import de.compilerbau.main.old.parser.CExpr.*;
import org.junit.jupiter.api.Test;

/** Blatt 04, Schritt 6: erbt alle C-Int-Tests und prüft sie zusätzlich mit CInterpreterExpr. */
class InterpreterCexprTest extends InterpreterCintTest {

    @Override
    protected CInterpreter interpreter() {
        return new CInterpreterExpr();
    }

    @Test
    void multiplicationPrecedence() {
        assertEquals(7, eval(new AddCExpr(i(1), new MulCExpr(i(2), i(3))))); // 1 + 2 * 3
        assertEquals(9, eval(new MulCExpr(new AddCExpr(i(1), i(2)), i(3)))); // (1 + 2) * 3
    }

    @Test
    void division() {
        assertEquals(1, eval(new DivCExpr(new DivCExpr(i(8), i(4)), i(2)))); // 8 / 4 / 2
        assertEquals(4, eval(new DivCExpr(i(8), new DivCExpr(i(4), i(2))))); // 8 / (4 / 2)
    }

    @Test
    void unaryMinus() {
        assertEquals(-12, eval(new MulCExpr(new NegCExpr(i(3)), i(4)))); // -3 * 4
        assertEquals(-12, eval(new NegCExpr(new MulCExpr(i(3), i(4))))); // -(3 * 4)
        assertEquals(-9, eval(new MulCExpr(new NegCExpr(new AddCExpr(i(1), i(2))), i(3))));
    }

    @Test
    void divisionByZero() {
        assertThrows(ArithmeticException.class, () -> eval(new DivCExpr(i(1), i(0))));
    }
}
