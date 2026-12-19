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
      case EqualsExpr(Expr l, Expr r) -> new BoolVal(equals(eval(l), eval(r)));
      case NotEqualsExpr(Expr l, Expr r) -> new BoolVal(!equals(eval(l), eval(r)));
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

  protected boolean equals(Value v1, Value v2) {
    // bool == bool
    if (v1 instanceof BoolVal(boolean val1) && v2 instanceof BoolVal(boolean val2))
      return val1 == val2;
    // int == bool
    if (v1 instanceof IntVal val1 && v2 instanceof BoolVal(boolean val2))
      return isTruthy(val1) == val2;
    // bool == int
    if (v1 instanceof BoolVal(boolean val1) && v2 instanceof IntVal val2)
      return val1 == isTruthy(val2);
    // int == int
    if (v1 instanceof IntVal(int val1) && v2 instanceof IntVal(int val2)) return val1 == val2;
    throw new RuntimeException("boolean expected");
  }
}
