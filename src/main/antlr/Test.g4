grammar Test;

cexpr : eform EOF ;

eform   : atom              #atomExpr
        | '-' atom          #unaryMinusExpr
        | eform '*' eform   #mulExpr
        | eform '/' eform   #divExpr
        | eform '+' eform   #addExpr
        | eform '-' eform   #subExpr
        ;

atom    : INT               #intLit
        | '(' eform ')'     #parenExpr
        ;

INT        : [0-9]+ ;

WS         : [ \t\r\n]+ -> skip ;
COMMENT    : '//' ~[\r\n]* -> skip ;
