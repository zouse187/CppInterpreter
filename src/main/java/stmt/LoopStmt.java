package stmt;

import expr.Expr;

public record LoopStmt(Expr cond, BlockStmt blockStmt) implements Stmt {}
