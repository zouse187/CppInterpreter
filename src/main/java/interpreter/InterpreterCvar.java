package interpreter;

import expr.Expr;
import expr.VarExpr;
import java.util.List;
import java.util.Optional;
import stmt.*;
import symbols.Env;
import symbols.SemaInfo;
import types.BuiltinType;
import types.Type;
import values.IntVal;
import values.Value;

public class InterpreterCvar extends InterpreterCexpr {
  protected SemaInfo sema;
  protected Env env;
  protected Value last;

  public Value interpret(List<Stmt> stmts, SemaInfo semaInfo) {
    sema = semaInfo;
    env = sema.globalEnv;
    last = null;

    stmts.forEach(this::exec);

    return last;
  }

  @Override
  protected Value eval(Expr expr) {
    return switch (expr) {
      case VarExpr v -> {
        int depth = sema.decls.get(v).depth();
        yield env.get(v.name(), depth);
      }
      default -> super.eval(expr);
    };
  }

  protected void exec(Stmt stmt) {
    switch (stmt) {
      case ExprStmt(Expr expr) -> last = eval(expr);
      case VarDecl(Type type, String name, Optional<Expr> init) -> {
        Value i = init.map(this::eval).orElseGet(() -> defaultFor(type));
        env.define(name, i);
      }
      case Assignment a -> {
        Value i = eval(a.expr());
        int depth = sema.assignments.get(a).depth();
        env.assign(a.name(), i, depth);
      }
      case BlockStmt(List<Stmt> stmts) -> {
        env = new Env(env);
        stmts.forEach(this::exec);
        env = env.parent();
      }
      default -> throw new RuntimeException("unexpected statement");
    }
  }

  protected Value defaultFor(Type t) {
    if (t == BuiltinType.INT) return new IntVal(0);
    throw new RuntimeException("(internal error) unsupported type");
  }
}
