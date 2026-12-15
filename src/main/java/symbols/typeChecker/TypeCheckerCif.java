package symbols.typeChecker;

import static types.BuiltinType.BOOL;
import static types.BuiltinType.INT;

import expr.*;
import java.util.List;
import stmt.*;
import symbols.Resolution;
import symbols.Scope;
import symbols.SemaInfo;
import types.Type;

public class TypeCheckerCif {
  protected SemaInfo sema;
  protected Scope scope;

  public SemaInfo check(List<Stmt> stmts, SemaInfo semaInfo) {
    sema = semaInfo;
    stmts.forEach(this::check);
    return sema;
  }

  protected Type check(Expr expr) {
    Type type =
        switch (expr) {
          case IntLiteral _ -> INT;
          case AddExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case SubExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case MulExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case DivExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case VarExpr e -> {
            Stmt d = sema.decls.get(e).decl();
            if (d instanceof VarDecl v) yield v.type();
            throw new RuntimeException("variable expected");
          }
          case BoolLiteral _ -> BOOL;
          case LessThanExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case GreaterThanExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == INT && t2 == INT) yield INT;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case EqualsExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == t2) yield t1;
            if (t1 == INT && t2 == BOOL) yield BOOL;
            if (t1 == BOOL && t2 == INT) yield BOOL;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          case NotEqualsExpr(Expr l, Expr r) -> {
            Type t1 = check(l);
            Type t2 = check(r);
            if (t1 == t2) yield t1;
            if (t1 == INT && t2 == BOOL) yield BOOL;
            if (t1 == BOOL && t2 == INT) yield BOOL;
            throw new RuntimeException(l + " should be same type as " + r);
          }
          default -> throw new RuntimeException("unexpected expression");
        };
    sema.types.put(expr, type);
    return type;
  }

  protected void check(Stmt stmt) {
    scope = sema.symbols.get(stmt);

    switch (stmt) {
      case ExprStmt(Expr e) -> check(e);
      case VarDecl v -> {
        Type t1 = v.type();
        Type t2 = v.init().map(this::check).orElse(t1);
        if (t1 != t2) throw new RuntimeException(v.name() + " should be same type as " + v.init());
      }
      case Assignment(String s, Expr e) -> {
        Resolution r = scope.resolve(s);
        Stmt v = r.decl();
        if (!(v instanceof VarDecl varDecl)) {
          throw new RuntimeException(s + " is not defined");
        }
        Type t1 = varDecl.type();
        Type t2 = check(e);
        if (t1 != t2) throw new RuntimeException(s + " should be same type as " + e);
      }
      case BlockStmt(List<Stmt> s) -> s.forEach(this::check);
      case IfStmt(Expr cond, BlockStmt thenBlock, BlockStmt elseBlock) -> {
        check(cond);
        check(thenBlock);
        check(elseBlock);
      }
      case LoopStmt(Expr cond, BlockStmt blockStmt) -> {
        check(cond);
        check(blockStmt);
      }
      default -> throw new RuntimeException("unexpected statement");
    }
  }

  protected Type check(Type type) {
    return type;
  }
}
