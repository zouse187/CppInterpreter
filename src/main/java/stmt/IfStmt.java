package stmt;

import expr.Expr;

public record IfStmt(Expr cond, BlockStmt thenBlock, BlockStmt elseBlock) implements Stmt {}
