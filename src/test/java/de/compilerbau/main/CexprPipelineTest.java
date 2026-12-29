package de.compilerbau.main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.compilerbau.antlr.cpp.CppLexer;
import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.CLexer;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Blatt 04, Schritt 5.3 + 6: die Beispiele durch beide Varianten (RD-Parser, ANTLR). */
class CexprPipelineTest {

    private static CExpr rdParser(String input) {
        return new CParser().parse(new CLexer(CharStreams.fromString(input)).scan());
    }

    private static CExpr antlr(String input) {
        CppParser parser =
                new CppParser(new CommonTokenStream(new CppLexer(CharStreams.fromString(input))));
        CExpr ast = (CExpr) new AstBuilder().visit(parser.cexpr());
        assertEquals(0, parser.getNumberOfSyntaxErrors(), "Syntaxfehler in: " + input);
        return ast;
    }

    private static int eval(CExpr ast) {
        return CInterpreter.Value.asInt(new CInterpreterExpr().eval(ast));
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '=',
            value = {
                "1 + 2 * 3     = 7",
                "(1 + 2) * 3   = 9",
                "8 / 4 / 2     = 1",
                "(8 / 4) / 2   = 1",
                "8 / (4 / 2)   = 4",
                "7 - 2 - 1     = 4",
                "7 - (2 - 1)   = 6",
                "-3 * 4        = -12",
                "-(3 * 4)      = -12",
                "-(1 + 2) * 3  = -9",
            })
    void bothVariants(String input, int expected) {
        CExpr rd = rdParser(input);
        CExpr antlr = antlr(input);

        assertEquals(rd, antlr, "beide Parser sollen denselben AST liefern");
        assertEquals(expected, eval(rd));
        assertEquals(expected, eval(antlr));
    }
}
