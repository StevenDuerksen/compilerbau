package de.compilerbau.main;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;

public class CAstBuilderVar extends AstBuilder {

    @Override
    public List<CStmt> visitCvar(CppParser.CvarContext ctx) {

        List<CStmt> stmts = new ArrayList<>();
        for (CppParser.StmtContext elem : ctx.stmt()) {
            Object tmp = visit(elem);
            if (!(tmp instanceof CStmt)) {
                throw new RuntimeException("Expression Expected");
            }
            stmts.add((CStmt) tmp);
        }

        return stmts;
    }

    @Override
    public CStmt visitExprStmt(CppParser.ExprStmtContext ctx) {

        Object tmp = visit(ctx.eform());
        if (!(tmp instanceof CExpr)) {
            throw new RuntimeException("Expression Expected");
        }
        return new CStmt.ExprCStmt((CExpr) tmp);
    }

    @Override
    public CStmt visitVarDecl(CppParser.VarDeclContext ctx) {
        String name = ctx.ID().getText();
        CType type =
                switch (ctx.type().getText()) {
                    case "int" -> CType.Buildin.INT;
                    default ->
                            throw new RuntimeException("unexpected type: " + ctx.type().getText());
                };

        if (ctx.eform() == null) {
            return new CStmt.VarDeclCStmt(type, name, Optional.empty());
        }

        Object tmp = visit(ctx.eform());

        if (!(tmp instanceof CExpr)) {
            throw new RuntimeException("Expression Expected");
        }
        Optional<CExpr> init = Optional.of((CExpr) tmp);

        return new CStmt.VarDeclCStmt(type, name, init);
    }

    @Override
    public CStmt visitBlockStmt(CppParser.BlockStmtContext ctx) {
        List<CStmt> stmts = new ArrayList<>();
        for (CppParser.StmtContext elem : ctx.stmt()) {
            Object tmp = visit(elem);
            if (!(tmp instanceof CStmt)) {
                throw new RuntimeException("Expression Expected");
            }
            stmts.add((CStmt) tmp);
        }

        return new CStmt.BlockCStmt(stmts);
    }

    @Override
    public CStmt visitAssignStmt(CppParser.AssignStmtContext ctx) {
        String name = ctx.ID().getText();
        CExpr.VarCExpr target = new CExpr.VarCExpr(name);
        Object tmp = visit(ctx.eform());

        if (!(tmp instanceof CStmt)) {
                throw new RuntimeException("Expression Expected");
        }

        return new CStmt.AssignCStmt(target, (CExpr)tmp);
    }

}
