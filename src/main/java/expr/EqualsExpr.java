package expr;

public record EqualsExpr(Expr left, Expr right) implements Expr {}
