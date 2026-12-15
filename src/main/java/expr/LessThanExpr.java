package expr;

public record LessThanExpr(Expr left, Expr right) implements Expr {}
