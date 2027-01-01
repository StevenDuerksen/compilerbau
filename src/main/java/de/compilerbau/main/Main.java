package de.compilerbau.main;

import de.compilerbau.antlr.cpp.CppLexer;
import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CStmt;
import java.util.List;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class Main {

    static void main(String... args) {

        while (true) {
            String input = IO.readln("cif?> ");

            if (input == null || input.equals("exit")) break;

            try {
                // 1. Lexer
                CppLexer lexer = new CppLexer(CharStreams.fromString(input));

                CommonTokenStream tokens = new CommonTokenStream(lexer);

                // 2. Parser
                CppParser parser = new CppParser(tokens);
                var tree = parser.cif();

                if (parser.getNumberOfSyntaxErrors() > 0) {
                    IO.println("Syntaxfehler");
                    continue;
                }

                // 3. AST-Builder
                CAstBuilderIf builder = new CAstBuilderIf();
                List<CStmt> ast = builder.visitCif(tree);

                // 4. Nameresolver
                SemaInfo sema = new SemaInfo();
                NameResolverCIf resolver = new NameResolverCIf();
                resolver.resolve(ast, sema);

                // 5. TypeChecker
                new TypeCheckerCIf().check(ast, sema);

                // 6. Interpreter
                CInterpreterIf interpreter = new CInterpreterIf();
                CInterpreter.Value result = interpreter.interpret(ast, sema);

                IO.println(result);

            } catch (RuntimeException e) {
                IO.println("Fehler: " + e.getMessage());
            }
        }
    }
}
