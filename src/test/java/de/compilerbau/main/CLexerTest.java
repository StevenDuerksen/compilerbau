package de.compilerbau.main;

import static org.junit.jupiter.api.Assertions.*;

import de.compilerbau.main.old.CLexer;
import de.compilerbau.main.old.token.CToken;
import de.compilerbau.main.old.token.CTokenKind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.junit.jupiter.api.Test;

/** Blatt 03/04: Lexer einzeln testen (String -> Token). */
class CLexerTest {

    /** Baut eine Tokenliste inkl. EOF, z.B. toks("(", "1", "+", "2", ")"). */
    static List<CToken> toks(String... parts) {
        List<CToken> list = new ArrayList<>();
        for (String p : parts) {
            CTokenKind kind =
                    p.chars().allMatch(Character::isDigit)
                            ? CTokenKind.INT
                            : Arrays.stream(CTokenKind.values())
                                    .filter(k -> p.equals(k.symbol))
                                    .findFirst()
                                    .orElseThrow();
            list.add(new CToken(kind, p));
        }
        list.add(CToken.EOF);
        return list;
    }

    private List<CToken> scan(String input) {
        return new CLexer(CharStreams.fromString(input)).scan();
    }

    @Test
    void literal() {
        assertEquals(toks("42"), scan("42"));
    }

    @Test
    void addition() {
        assertEquals(toks("(", "1", "+", "2", ")"), scan("(1 + 2)"));
    }

    @Test
    void nested() {
        assertEquals(toks("(", "10", "-", "(", "3", "+", "5", ")", ")"), scan("(10 - (3 + 5))"));
    }

    @Test
    void mulDivUnaryMinus() {
        assertEquals(toks("-", "8", "/", "4", "*", "2"), scan("-8 / 4 * 2"));
    }

    @Test
    void whitespace() {
        assertEquals(toks("(", "1", "+", "2", ")"), scan("  (\t1+\n 2 )  "));
    }

    @Test
    void lineComment() {
        assertEquals(toks("1", "+", "2"), scan("1 + 2 // Kommentar"));
    }

    @Test
    void unexpectedCharacter() {
        assertThrows(RuntimeException.class, () -> scan("1 % 2"));
    }
}
