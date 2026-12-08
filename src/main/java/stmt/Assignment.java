package stmt;

import expr.Expr;

public record Assignment(String name, Expr expr) implements Stmt {}
