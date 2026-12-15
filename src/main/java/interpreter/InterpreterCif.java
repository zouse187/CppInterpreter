package interpreter;

import expr.*;
import stmt.BlockStmt;
import stmt.IfStmt;
import stmt.LoopStmt;
import stmt.Stmt;
import values.BoolVal;
import values.IntVal;
import values.Value;

public class InterpreterCif extends InterpreterCvar {
  @Override
  protected Value eval(Expr expr) {
    return switch (expr) {
      case BoolLiteral(boolean v) -> new BoolVal(v);
      case LessThanExpr(Expr l, Expr r) -> new BoolVal(Value.asInt(eval(l)) < Value.asInt(eval(r)));
      case GreaterThanExpr(Expr l, Expr r) ->
          new BoolVal(Value.asInt(eval(l)) > Value.asInt(eval(r)));
      case EqualsExpr(Expr l, Expr r) -> new BoolVal(isTruthy(eval(l)) == isTruthy(eval(r)));
      case NotEqualsExpr(Expr l, Expr r) -> new BoolVal(isTruthy(eval(l)) != isTruthy(eval(r)));
      default -> super.eval(expr);
    };
  }

  @Override
  protected void exec(Stmt stmt) {
    switch (stmt) {
      case IfStmt(Expr cond, BlockStmt thenBlock, BlockStmt elseBlock) -> {
        if (isTruthy(eval(cond))) exec(thenBlock);
        else exec(elseBlock);
      }
      case LoopStmt(Expr cond, BlockStmt blockStmt) -> {
        while (isTruthy(eval(cond))) exec(blockStmt);
      }
      default -> super.exec(stmt);
    }
  }

  protected boolean isTruthy(Value v) {
    return switch (v) {
      case IntVal val -> val.v() != 0;
      case BoolVal val -> val.v();
      default -> true;
    };
  }
}
