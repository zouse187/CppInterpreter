package symbols.typeChecker;

import expr.CallExpr;
import expr.Expr;
import expr.VarExpr;
import java.util.*;
import stmt.*;
import symbols.SemaInfo;
import types.BuiltinType;
import types.FunType;
import types.Type;

public class TypeCheckerCfun extends TypeCheckerCif {
  protected Deque<Type> funStack;

  @Override
  public SemaInfo check(List<Stmt> stmts, SemaInfo semaInfo) {
    funStack = new ArrayDeque<>();
    return super.check(stmts, semaInfo);
  }

  @Override
  protected Type check(Expr expr) {
    Type type =
        switch (expr) {
          case CallExpr(Expr name, List<Expr> args) -> {
            Type nameType = check(name);
            if (!(nameType instanceof FunType(List<Type> params, Type rt)))
              throw new RuntimeException("call: function expected");

            if (name instanceof VarExpr v && sema.decls.get(v).decl() instanceof FunDecl f)
              checkArgsWithDefaults(args, f.params());
            else checkArguments(args, params);

            yield rt;
          }

          case VarExpr e -> {
            Stmt decl = sema.decls.get(e).decl();
            yield switch (decl) {
              case FunDecl f -> funType(f);
              default -> super.check(e);
            };
          }

          default -> super.check(expr);
        };

    sema.types.put(expr, type);
    return type;
  }

  @Override
  protected void check(Stmt stmt) {
    scope = sema.symbols.get(stmt);

    switch (stmt) {
      case FunDecl(Type type, String name, List<VarDecl> params, BlockStmt body) -> {
        check(type);

        funStack.push(type);
        params.forEach(this::check);
        check(body);
        funStack.pop();
      }

      case ReturnStmt(Expr e) -> {
        if (funStack.isEmpty()) throw new RuntimeException("return outside function");
        Type expectedType = funStack.peek();
        Type returnType = check(e);

        if (expectedType == BuiltinType.VOID)
          throw new RuntimeException("cant return in void-function");
        if (expectedType != returnType)
          throw new RuntimeException("FunType should be same type as " + e);
      }

      default -> super.check(stmt);
    }
  }

  protected FunType funType(FunDecl f) {
    return new FunType(f.params().stream().map(VarDecl::type).toList(), f.type());
  }

  protected void checkArgsWithDefaults(List<Expr> args, List<VarDecl> params) {
    if (args.size() > params.size())
      throw new RuntimeException("arguments in funcall exceed params in fundecl");

    // remaining params must have init expression (default value)
    boolean missingInit =
        params.stream().skip(args.size()).map(VarDecl::init).anyMatch(Optional::isEmpty);
    if (missingInit)
      throw new RuntimeException("found at least one remaining param w/o init expression");

    // check matching types: args vs. params (from left side of params)
    List<Type> paramTypes = params.stream().limit(args.size()).map(VarDecl::type).toList();
    checkArguments(args, paramTypes);
  }

  protected void checkArguments(List<Expr> args, List<Type> params) {
    if (args.size() != params.size())
      throw new RuntimeException("call: need as many args as params");

    // check matching types: args vs. params
    for (int i = 0; i < args.size(); i++) {
      Type param = check(params.get(i));
      Type arg = check(args.get(i));
      if (param != arg)
        throw new RuntimeException(params.get(i).name() + " should be same type as " + args.get(i));
    }
  }
}
