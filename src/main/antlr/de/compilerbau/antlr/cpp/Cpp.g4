grammar Cpp;

@header {
package de.compilerbau.antlr.cpp;
}


// ---------- Startregeln: eine pro Sprachstufe (wie lexpr/lvar bei Lispy) ----------
cexpr : eform EOF;
cvar  : stmt* EOF;

// ---------- Anweisungen (C-Var) ----------
stmt      : exprStmt
          | varDecl
          | blockStmt
          | assignStmt
          ;

exprStmt  : eform ';' ;                    // x + 1;
varDecl   : type ID ('=' eform)? ';' ;     // int x;   int x = 42;
blockStmt : '{' stmt* '}' ;                // { ... }
assignStmt: ID '=' eform ';' ;

type      : 'int' ;

// ---------- Ausdrücke (C-Expr) ----------
eform : primary                        #Atom
      | eform op=('*' | '/') eform     #DotExpr
      | eform op=('+' | '-') eform     #LineExpr
      ;

primary : '-' primary      #Neg
        | '(' eform ')'    #Parens
        | INT              #Int
        | ID               #Id
        ;

INT     : [0-9]+ ;
ID      : [a-z][a-zA-Z0-9]* ;

// Lexer
WS    : [ \t\r\n]+ -> skip ;
LINE_COMMENT : '//' ~[\r\n]* -> skip ;
