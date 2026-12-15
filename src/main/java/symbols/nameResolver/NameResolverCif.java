package symbols.nameResolver;

import expr.*;
import java.util.List;
import stmt.BlockStmt;
import stmt.IfStmt;
import stmt.LoopStmt;
import stmt.Stmt;

public class NameResolverCif extends NameResolverCvar {
  @Override
  protected void resolve(Stmt stmt) {
    sema.symbols.put(stmt, scope);

    switch (stmt) {
      case IfStmt(Expr cond, BlockStmt thanBlock, BlockStmt elseBlock) -> {
        resolve(cond);
        resolve(thanBlock);
        resolve(elseBlock);
      }
      case LoopStmt(Expr cond, BlockStmt blockStmt) -> {
        resolve(cond);
        resolve(blockStmt);
      }
      default -> super.resolve(stmt);
    }
  }

  @Override
  protected void resolve(Expr expr) {
    switch (expr) {
      case BoolLiteral _ -> {}
      case LessThanExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case GreaterThanExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case EqualsExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      case NotEqualsExpr(Expr l, Expr r) -> List.of(l, r).forEach(this::resolve);
      default -> super.resolve(expr);
    }
  }
}
