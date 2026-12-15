package expr;

public record NotEqualsExpr(Expr left, Expr right) implements Expr {}
