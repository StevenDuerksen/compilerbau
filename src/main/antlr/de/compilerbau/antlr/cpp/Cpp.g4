grammar Cpp;

@header {
package de.compilerbau.antlr.cpp;
}


// ---------- Startregeln: eine pro Sprachstufe (wie lexpr/lvar bei Lispy) ----------
cexpr : eform EOF;
cvar  : stmt* EOF;
cif   : stmt* EOF;

// ---------- Anweisungen (C-Var) ----------
stmt      : exprStmt
          | varDecl
          | blockStmt
          | assignStmt
          | ifStmt
          | whileStmt
          | forStmt
          ;

exprStmt  : eform ';' ;                    // x + 1;
varDecl   : type ID ('=' eform)? ';' ;     // int x;   int x = 42;
blockStmt : '{' stmt* '}' ;                // { ... }
assignStmt: ID '=' eform ';' ;
controlBlock : '{' stmt+ '}' ;

ifStmt : 'if' '(' condition=eform ')'
         thenBranch=controlBlock
         ('else' elseBranch=controlBlock)?
       ;

whileStmt : 'while' '(' condition=eform ')'
            body=controlBlock
          ;

forStmt : 'for' '(' type counter=ID '=' init=eform ';' condition=eform ';' target=ID '=' update=eform ')'
          body=controlBlock
        ;

type      : 'int'
          | 'bool'
          ;

// ---------- Ausdrücke (C-Expr) ----------
eform : primary                        #Atom
      | eform op=('*' | '/') eform     #DotExpr
      | eform op=('+' | '-') eform     #LineExpr
      | eform op=('<' | '>') eform     #RelExpr
      | eform op=('==' | '!=') eform   #EqualityExpr
      ;

primary : '-' primary        #Neg
        | '(' eform ')'      #Parens
        | INT                #Int
        | ID                 #Id
        | ('true' | 'false') #Bool
        ;

INT     : [0-9]+ ;
ID      : [a-z][a-zA-Z0-9]* ;

// Lexer
WS    : [ \t\r\n]+ -> skip ;
LINE_COMMENT : '//' ~[\r\n]* -> skip ;
ERROR_CHAR : . ;