package symbols.nameResolver;

import expr.*;
import java.util.List;
import java.util.Optional;
import stmt.*;
import symbols.Resolution;
import symbols.Scope;
import symbols.SemaInfo;
import types.Type;

public class NameResolverCvar {
  protected SemaInfo sema;
  public Scope scope;

  public SemaInfo resolve(List<Stmt> stmts, SemaInfo semaInfo) {
    sema = semaInfo;
    scope = sema.globalScope;
    stmts.forEach(this::resolve);
    return sema;
  }

  protected void resolve(Stmt stmt) {
    sema.symbols.put(stmt, scope);

    switch (stmt) {
      case ExprStmt(Expr expr) -> resolve(expr);
      case VarDecl(Type type, String name, Optional<Expr> init) -> {
        init.ifPresent(this::resolve);
        resolve(type);
        scope.bind(name, stmt);
      }
      case Assignment a -> {
        resolve(a.expr());
        Resolution res = scope.resolve(a.name());
        sema.assignments.put(a, res);
      }
      case BlockStmt(List<Stmt> stmts) -> {
        beginScope();
        stmts.forEach(this::resolve);
        endScope();
      }
      default -> throw new RuntimeException("unexpected statement");
    }
  }

  protected void resolve(Type type) {} // wird später erweitert

  protected void resolve(Expr expr) {
    switch (expr) {
      case IntLiteral _ -> {}
      case AddExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case SubExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case MulExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case DivExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case VarExpr e -> {
        Resolution res = scope.resolve(e.name());
        sema.decls.put(e, res);
      }
      default -> throw new RuntimeException("unexpected expression");
    }
  }

  protected void beginScope() {
    scope = new Scope(scope);
  }

  protected void endScope() {
    if (scope.parent() == null) throw new RuntimeException("no parent scope available");
    scope = scope.parent();
  }
}
