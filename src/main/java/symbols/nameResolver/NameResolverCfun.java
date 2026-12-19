package symbols.nameResolver;

import expr.CallExpr;
import expr.Expr;
import java.util.List;
import stmt.*;
import symbols.Scope;
import symbols.SemaInfo;
import types.Type;

public class NameResolverCfun extends NameResolverCif {
  @Override
  public SemaInfo resolve(List<Stmt> stmts, SemaInfo semaInfo) {
    hoistFunctions(stmts, semaInfo.globalScope);
    return super.resolve(stmts, semaInfo);
  }

  @Override
  protected void resolve(Stmt stmt) {
    sema.symbols.put(stmt, scope);

    switch (stmt) {
      case FunDecl(Type t, String s, List<VarDecl> v, BlockStmt b) -> {
        resolve(t);

        beginScope();

        v.forEach(this::resolve);
        resolve(b);

        endScope();
      }
      case ReturnStmt(Expr e) -> resolve(e);
      default -> super.resolve(stmt);
    }
  }

  @Override
  protected void resolve(Expr expr) {
    switch (expr) {
      case CallExpr(Expr n, List<Expr> e) -> {
        resolve(n);
        e.forEach(this::resolve);
      }
      default -> super.resolve(expr);
    }
  }

  protected void hoistFunctions(List<Stmt> stmts, Scope scope) {
    for (Stmt s : stmts) if (s instanceof FunDecl f) scope.bind(f.name(), s);
  }
}
