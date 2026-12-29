package de.compilerbau.main;

import static de.compilerbau.main.CLexerTest.toks;
import static org.junit.jupiter.api.Assertions.*;

import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CExpr.*;
import de.compilerbau.main.old.parser.CParser;
import org.junit.jupiter.api.Test;

/** Blatt 03/04: RD-Parser einzeln testen (Token -> AST). */
class CParserTest {

    private CExpr parse(String... parts) {
        return new CParser().parse(toks(parts));
    }

    private static CExpr i(int v) {
        return new CIntLiteral(v);
    }

    @Test
    void literal() {
        assertEquals(i(42), parse("42"));
    }

    @Test
    void addition() {
        assertEquals(new AddCExpr(i(1), i(2)), parse("(", "1", "+", "2", ")"));
    }

    @Test
    void subtractionOperandOrder() {
        assertEquals(new SubCExpr(i(7), i(2)), parse("7", "-", "2"));
        assertEquals(new SubCExpr(i(2), i(7)), parse("2", "-", "7"));
    }

    @Test
    void nested() {
        // ((1 + 2) - 3)
        assertEquals(
                new SubCExpr(new AddCExpr(i(1), i(2)), i(3)),
                parse("(", "(", "1", "+", "2", ")", "-", "3", ")"));
        // (10 - (3 + 5))
        assertEquals(
                new SubCExpr(i(10), new AddCExpr(i(3), i(5))),
                parse("(", "10", "-", "(", "3", "+", "5", ")", ")"));
    }

    @Test
    void leftAssociative() {
        assertEquals(new SubCExpr(new SubCExpr(i(7), i(2)), i(1)), parse("7", "-", "2", "-", "1"));
        assertEquals(new DivCExpr(new DivCExpr(i(8), i(4)), i(2)), parse("8", "/", "4", "/", "2"));
    }

    @Test
    void precedence() {
        assertEquals(new AddCExpr(i(1), new MulCExpr(i(2), i(3))), parse("1", "+", "2", "*", "3"));
        assertEquals(new MulCExpr(new NegCExpr(i(3)), i(4)), parse("-", "3", "*", "4"));
        assertEquals(
                new MulCExpr(new NegCExpr(new AddCExpr(i(1), i(2))), i(3)),
                parse("-", "(", "1", "+", "2", ")", "*", "3"));
    }

    @Test
    void extraTokenAfterExpression() {
        assertThrows(RuntimeException.class, () -> parse("1", "2"));
        assertThrows(RuntimeException.class, () -> parse("(", "1", "+", "2", ")", ")"));
    }

    @Test
    void missingClosingParen() {
        assertThrows(RuntimeException.class, () -> parse("(", "1", "+", "2"));
    }
}
