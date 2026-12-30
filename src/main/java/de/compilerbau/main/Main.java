package de.compilerbau.main;

import java.util.List;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import de.compilerbau.antlr.cpp.CppLexer;
import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CStmt;

public class Main {

    static void main(String... args) {

        while (true) {
            String input = IO.readln("cvar?> ");

            if (input == null || input.equals("exit")) break;

            try {
                // 1. Lexer
                CppLexer lexer = new CppLexer(
                        CharStreams.fromString(input));

                CommonTokenStream tokens = new CommonTokenStream(lexer);

                // 2. Parser
                CppParser parser = new CppParser(tokens);
                var tree = parser.cvar();

                if (parser.getNumberOfSyntaxErrors() > 0) {
                    IO.println("Syntaxfehler");
                    continue;
                }

                // 3. AST-Builder
                CAstBuilderVar builder = new CAstBuilderVar();
                List<CStmt> ast = builder.visitCvar(tree);

                // 4. Nameresolver
                SemaInfo sema = new SemaInfo();
                NameResolverCVar resolver = new NameResolverCVar();
                resolver.resolve(ast, sema);

                // 5. Interpreter
                CInterpreterVar interpreter = new CInterpreterVar();
                CInterpreter.Value result = interpreter.interpret(ast, sema);

                IO.println(result);

            } catch (RuntimeException e) {
                IO.println("Fehler: " + e.getMessage());
            }
        }
    }
}