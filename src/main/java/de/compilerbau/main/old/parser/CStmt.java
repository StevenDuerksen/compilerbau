package de.compilerbau.main.old.parser;

import java.util.List;
import java.util.Optional;

public sealed interface CStmt {
    record VarDeclCStmt(CType type, String name, Optional<CExpr> init) implements CStmt {}

    record ExprCStmt(CExpr expr) implements CStmt {}

    record BlockCStmt(List<CStmt> stmts) implements CStmt {}

    record AssignCStmt(CExpr.VarCExpr target, CExpr value) implements CStmt {}

    record IfCStmt(
        CExpr condition,
        BlockCStmt thenBranch,
        BlockCStmt elseBranch
    ) implements CStmt {}

    record WhileCStmt(
        CExpr condition,
        BlockCStmt body
    ) implements CStmt {}
}
