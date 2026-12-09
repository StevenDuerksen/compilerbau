package de.compilerbau.main.old.parser;

import java.util.List;
import java.util.Optional;

public sealed interface CStmt {
    record VarDeclCStmt(String name, CType type, Optional<CExpr> init) implements CStmt {}
    record ExprCStmt(CExpr expr) implements CStmt {}
    record BlockCStmt(List<CStmt> stmts) implements CStmt {}
}
