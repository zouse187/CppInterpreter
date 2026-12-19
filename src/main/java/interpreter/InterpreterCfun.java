package interpreter;

import expr.CallExpr;
import expr.Expr;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import stmt.*;
import symbols.Env;
import symbols.SemaInfo;
import types.Type;
import values.FunVal;
import values.NativeFunVal;
import values.UnitVal;
import values.Value;

public class InterpreterCfun extends InterpreterCif {
  public Value interpret(List<Stmt> stmts, SemaInfo semaInfo) {
    hoistFunctions(stmts, semaInfo.globalEnv);
    return super.interpret(stmts, semaInfo);
  }

  @Override
  protected Value eval(Expr expr) {
    return switch (expr) {
      case CallExpr(Expr name, List<Expr> args) -> {
        Value fn = eval(name);

        List<Value> as = args.stream().map(this::eval).map(this::copyValue).toList();

        // selfDefine vs. Builtin
        yield switch (fn) {
          case FunVal f -> apply(f, as);
          case NativeFunVal nf -> nf.apply(as);
          default -> throw new RuntimeException("(internal error) expected function");
        };
      }

      default -> super.eval(expr);
    };
  }

  @Override
  protected void exec(Stmt stmt) {
    switch (stmt) {
      case FunDecl _ -> {
        // env.define(name, new FunVal(params, body, env)) already done via hoistFunctions()
      }

      case ReturnStmt(Expr e) -> {
        Value v = eval(e);
        throw new ReturnSignal(v);
      }

      default -> super.exec(stmt);
    }
  }

  public Value apply(FunVal fn, List<Value> args) {
    Env previous = env;
    env = new Env(fn.env());

    // fill args list with default params (if needed)
    List<Value> as =
        Stream.concat(
                args.stream(),
                fn.params().stream()
                    .skip(args.size())
                    .map(VarDecl::init)
                    .map(Optional::orElseThrow)
                    .map(this::eval))
            .toList();

    // bind args to params in current env
    for (int i = 0; i < as.size(); i++) {
      String param = fn.params().get(i).name();
      Value val = as.get(i);
      env.define(param, val);
    }

    try {
      exec(fn.body());
    } catch (ReturnSignal ret) {
      return ret.value();
    } finally {
      env = previous;
    }

    return UnitVal.UNIT;
  }

  protected void hoistFunctions(List<Stmt> stmts, Env env) {
    for (Stmt s : stmts)
      if (s instanceof FunDecl(Type type, String name, List<VarDecl> params, BlockStmt body))
        env.define(name, new FunVal(params, body, env));
  }

  protected Value copyValue(Value value) {
    return value;
  }
}
