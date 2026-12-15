package expr;

public record GreaterThanExpr(Expr left, Expr right) implements Expr {}
