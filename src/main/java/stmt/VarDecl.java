package stmt;

import expr.Expr;
import java.util.Optional;
import types.Type;

public record VarDecl(String name, Type type, Optional<Expr> init) implements Stmt {}
