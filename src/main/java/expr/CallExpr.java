package expr;

import java.util.List;

public record CallExpr(Expr name, List<Expr> args) implements Expr {}
