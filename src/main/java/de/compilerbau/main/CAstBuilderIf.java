package de.compilerbau.main;

import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CExpr;
import de.compilerbau.main.old.parser.CStmt;
import de.compilerbau.main.old.parser.CType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CAstBuilderIf extends CAstBuilderVar {

    @Override
    public List<CStmt> visitIfStmt(CppParser.IfStmtContext ctx) {

        List<CStmt> stmts = new ArrayList<>();

        for(CppParser.StmtContext elem: ctx.stmts()) {

        }
    }

    private List<CStmt> statements(List<CppParser.StmtContext> contexts) {

        List<CStmt> result = new ArrayList<>();

        for (var ctx : contexts) {
            result.add((CStmt) visit(ctx));
        }

        return result;
    }

    private CExpr expr(CppParser.EformContext ctx) {
        return (CExpr) visit(ctx);
    }
}
