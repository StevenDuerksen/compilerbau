package de.compilerbau.main;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;

import de.compilerbau.antlr.cpp.CppLexer;
import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.CLexer;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CParser;
import de.compilerbau.main.old.token.CToken;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

public class Main {
  static void main(String... args) throws IOException, URISyntaxException {

      CInterpreterVar interpreter = new CInterpreterVar();

      while (true) {
          String input = IO.readln("expr?> ");
          if (input == null || input.equals("exit")) break;

          CommonTokenStream tokens = new CommonTokenStream(
              new CppLexer(CharStreams.fromString(input)));

          CppParser parser = new CppParser(tokens);
          ParseTree tree = parser.cexpr();

          if (parser.getNumberOfSyntaxErrors() > 0) {
              IO.println("Es Gibt ein Syntax error dou idot!");
              continue;
          }

          //IO.println(tree.toStringTree(parser));

          CExpr ast = (CExpr) new AstBuilder().visit(tree);
          //IO.println(ast);

          // 4. Interpreter: AST -> Wert
          try {
              IO.println(CInterpreter.Value.asInt(interpreter.eval(ast)));
          } catch (RuntimeException e) {
              IO.println("Fehler: " + e.getMessage());           // z. B. Division durch 0
          }
      }

    //CommonTokenStream tokens = new CommonTokenStream(lexer);
    //HelloParser parser = new HelloParser(tokens);

    //ParseTree tree = parser.start(); // Start-Regel
    //IO.println(tree.toStringTree(parser));

    // Einlesen über den Classpath (für Ressourcen)
    /*IO.readln("next?> ");
    try (InputStream in = Main.class.getResourceAsStream("/cpp/Makefile")) {
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      IO.println("\n\n/cpp/Makefile");
      IO.println(text);
    }

    // Einlesen direkt über Dateisystem (nur für nicht-Ressourcen!)
    IO.readln("next?> ");
    URL url = Main.class.getResource("/cpp/Makefile");
    String txt = Files.readString(Path.of(url.toURI()), StandardCharsets.UTF_8);
    IO.println("\n\n/cpp/Makefile");
    IO.println(txt);*/
  }
}


//    while (true) {
//        String input = IO.readln("expr?> ");
//        if(input.equals("exit")) System.exit(0);
//
//        CLexer lexer = new CLexer(CharStreams.fromString(input));
//        List<CToken> tokens = lexer.scan();
//
//        CParser parser = new CParser();
//        CExpr ast = parser.parse(tokens);
//
//        IO.println(ast);
//
//        CInterpreterExpr.InterpreterCintExpr interpreter = new CInterpreterExpr().new InterpreterCintExpr();
//        CInterpreterExpr.Value result = interpreter.eval(ast);
//
//        IO.println(CInterpreterExpr.Value.asInt(result));
//    }
