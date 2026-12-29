package de.compilerbau.main;

import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import java.util.ArrayList;
import java.util.List;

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
}
