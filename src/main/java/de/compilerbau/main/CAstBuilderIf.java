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
    public List<CStmt> visitCif(CppParser.CifContext ctx) {
        return statements(ctx.stmt());
    }

    @Override
    public CStmt.BlockCStmt visitControlBlock(CppParser.ControlBlockContext ctx) {
        return new CStmt.BlockCStmt(statements(ctx.stmt()));
    }

    @Override
    public CStmt visitIfStmt(CppParser.IfStmtContext ctx) {
        CExpr condition = expr(ctx.condition);
        CStmt.BlockCStmt thenBranch = visitControlBlock(ctx.thenBranch);

        CStmt.BlockCStmt elseBranch = new CStmt.BlockCStmt(List.of());
        if (ctx.elseBranch != null) {
            elseBranch = visitControlBlock(ctx.elseBranch);
        }

        return new CStmt.IfCStmt(condition, thenBranch, elseBranch);
    }

    @Override
    public CStmt visitWhileStmt(CppParser.WhileStmtContext ctx) {
        return new CStmt.WhileCStmt(expr(ctx.condition), visitControlBlock(ctx.body));
    }

    @Override
    public CStmt visitForStmt(CppParser.ForStmtContext ctx) {
        CType type = typeForm(ctx.type());
        CExpr init = expr(ctx.init);
        CExpr condition = expr(ctx.condition);
        CExpr update = expr(ctx.update);
        CStmt body = visitControlBlock(ctx.body);

        CStmt counter = new CStmt.VarDeclCStmt(type, ctx.counter.getText(), Optional.of(init));

        CStmt step = new CStmt.AssignCStmt(new CExpr.VarCExpr(ctx.target.getText()), update);
        CStmt loop = new CStmt.WhileCStmt(condition, new CStmt.BlockCStmt(List.of(body, step)));

        return new CStmt.BlockCStmt(List.of(counter, loop));
    }

    @Override
    public CExpr visitBool(CppParser.BoolContext ctx) {
        return new CExpr.BoolLiteral(ctx.getText().equals("true"));
    }

    @Override
    public CExpr visitRelExpr(CppParser.RelExprContext ctx) {
        CExpr l = (CExpr) visit(ctx.eform(0));
        CExpr r = (CExpr) visit(ctx.eform(1));
        return ctx.op.getText().equals("<")
                ? new CExpr.LessThanCExpr(l, r)
                : new CExpr.GreaterThanCExpr(l, r);
    }

    @Override
    public CExpr visitEqualityExpr(CppParser.EqualityExprContext ctx) {
        CExpr l = (CExpr) visit(ctx.eform(0));
        CExpr r = (CExpr) visit(ctx.eform(1));
        return ctx.op.getText().equals("==")
                ? new CExpr.EqualCExpr(l, r)
                : new CExpr.NotEqualCExpr(l, r);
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
