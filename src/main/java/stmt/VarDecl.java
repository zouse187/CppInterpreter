package stmt;

import expr.Expr;
import java.util.Optional;
import types.Type;

public record VarDecl(Type type, String name, Optional<Expr> init) implements Stmt {}
