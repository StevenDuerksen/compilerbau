grammar Cpp;

@header {
package de.compilerbau.antlr.cpp;
}


// ---------- Startregeln: eine pro Sprachstufe (wie lexpr/lvar bei Lispy) ----------
cexpr : eform EOF;
cvar  : stmt* EOF ;

// ---------- Anweisungen (C-Var) ----------
stmt      : exprStmt
          | varDecl
          | blockStmt
          ;

exprStmt  : eform ';' ;                    // x + 1;
varDecl   : type ID ('=' eform)? ';' ;     // int x;   int x = 42;
blockStmt : '{' stmt* '}' ;                // { ... }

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
