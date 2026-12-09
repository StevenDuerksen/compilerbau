package de.compilerbau.main;

import de.compilerbau.antlr.cpp.CppBaseVisitor;
import de.compilerbau.antlr.cpp.CppParser;
import de.compilerbau.main.old.parser.CExpr;

public class AstBuilder extends CppBaseVisitor<Object> {

    @Override
    public Object visitCexpr(CppParser.CexprContext ctx) {
        return visit(ctx.eform());
    }

    @Override
    public Object visitAtom(CppParser.AtomContext ctx) {
        return visit(ctx.primary());
    }

    @Override
    public Object visitDotExpr(CppParser.DotExprContext ctx) {
        CExpr l = (CExpr) visit(ctx.eform(0));
        CExpr r = (CExpr) visit(ctx.eform(1));
        return ctx.op.getText().equals("*") ? new CExpr.MulCExpr(l, r) : new CExpr.DivCExpr(l, r);
    }

    @Override
    public Object visitLineExpr(CppParser.LineExprContext ctx) {
        CExpr l = (CExpr) visit(ctx.eform(0));
        CExpr r = (CExpr) visit(ctx.eform(1));
        return ctx.op.getText().equals("+") ? new CExpr.AddCExpr(l, r) : new CExpr.SubCExpr(l, r);
    }

    @Override
    public Object visitNeg(CppParser.NegContext ctx) {
        return new CExpr.NegCExpr((CExpr) visit(ctx.primary()));
    }

    @Override
    public Object visitParens(CppParser.ParensContext ctx) {
        return visit(ctx.eform());
    }

    @Override
    public Object visitInt(CppParser.IntContext ctx) {
        return new CExpr.CIntLiteral(Integer.parseInt(ctx.INT().getText()));
    }

    @Override
    public Object visitId(CppParser.IdContext ctx) {
        return new CExpr.VarCExpr(ctx.getText());
    }
}
