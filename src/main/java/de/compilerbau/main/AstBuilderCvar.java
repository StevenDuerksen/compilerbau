package de.compilerbau.main;

import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;

import java.util.List;
import java.util.Optional;

/** C-Var: erbt alle Ausdrücke von AstBuilder (C-Expr) und ergänzt Anweisungen. */
public class AstBuilderCvar extends AstBuilder {

    @Override
    public List<CStmt> visitCvar(CppParser.CvarContext ctx) {
        return ctx.stmt().stream().map(this::visit).map(this::asStmt).toList();
    }

    // stmt : exprStmt | varDecl | blockStmt  -> nicht überschreiben, hat genau ein Kind

    // x + 1;
    @Override
    public CStmt visitExprStmt(CppParser.ExprStmtContext ctx) {
        return new CStmt.ExprCStmt(asExpr(visit(ctx.eform())));
    }

    // int x;   int x = 42;
    @Override
    public CStmt visitVarDecl(CppParser.VarDeclContext ctx) {
        Optional<CExpr> init = Optional.ofNullable(ctx.eform()).map(e -> asExpr(visit(e)));
        return new CStmt.VarDeclCStmt(ctx.ID().getText(), typeFrom(ctx.type().getText()), init);
    }

    // { ... }
    @Override
    public CStmt visitBlockStmt(CppParser.BlockStmtContext ctx) {
        return new CStmt.BlockCStmt(ctx.stmt().stream().map(this::visit).map(this::asStmt).toList());
    }

    // ---------- Helpers ----------

    protected CExpr asExpr(Object o) {
        if (o instanceof CExpr e) return e;
        throw new RuntimeException("expression expected");
    }

    protected CStmt asStmt(Object o) {
        if (o instanceof CStmt s) return s;
        throw new RuntimeException("statement expected");
    }

    protected CType typeFrom(String s) {
        return switch (s) {
            case "int" -> CType.Builtin.INT;
            default -> throw new RuntimeException("unexpected type: " + s);
        };
    }
}
