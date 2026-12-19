package stmt;

import expr.Expr;

public record ReturnStmt(Expr expr) implements Stmt {}
