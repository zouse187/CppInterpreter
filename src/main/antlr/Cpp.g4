grammar Cpp;

// Parser
cfun       : sform* EOF ;
cif        : sform* EOF ;
cvar       : sform* EOF ;
cexpr      : eform EOF ;

eform      : compare (('==' | '!=') compare)*      #expr
           | eform '(' (eform (',' eform)*)? ')'   #funCall
           ;
compare    : lineOp (('<' | '>') lineOp)* ;
lineOp     : term (('+' | '-') term)* ;
term       : primary (('*' | '/') primary)* ;

primary    : '-' primary                           #unaryMinus
           | '(' eform ')'                         #paren
           | INT                                   #intLit
           | ID                                    #varExpr
           | ('true' | 'false')                    #boolLit
           ;

sform      : exprStmt | varDecl | assignment | blockStmt | ifStmt | whileLoop | forLoop | funDecl | returnStmt ;

exprStmt   : eform ';' ;
varDecl    : type ID ('=' eform)? ';' ;
assignment : ID '=' eform ';' ;
blockStmt  : '{' sform+ '}' ;
ifStmt     : 'if' '(' eform ')' blockStmt elseb? ;
elseb      : 'else' blockStmt ;
whileLoop  : 'while' '(' eform ')' blockStmt ;
forLoop    : 'for' '(' type ID '=' exprStmt exprStmt ID '=' eform ')' blockStmt ;
funDecl    : type ID '(' (param (',' param)*)? ')' blockStmt ;
param      : type ID ('=' eform)? ;
returnStmt : 'return' eform ';' ;

type       : 'int' | 'bool' | 'void' ;

// Lexer
INT        : [0-9]+ ;
ID         : [a-zA-Z][a-zA-Z_0-9]* ;

WS         : [ \t\r\n]+ -> skip ;
COMMENT    : '//' ~[\r\n]* -> skip ;




/*
eform   : atom              #atomExpr
        | '-' atom          #unaryMinusExpr
        | eform '*' eform   #mulExpr
        | eform '/' eform   #divExpr
        | eform '+' eform   #addExpr            <- Geht nicht: 8/(4/2) - 2 + 5 = -3 ???
        | eform '-' eform   #subExpr                           8/(4/2) - 2 + 5 = 7 !!!
        ;

atom    : INT               #intLit
        | '(' eform ')'     #parenExpr
        ;
*/
