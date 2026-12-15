import expr.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import stmt.*;
import types.BuiltinType;
import types.Type;

public class CppAstBuilderCif extends CppAstBuilderCvar {
  @Override
  public List<Stmt> visitCif(CppParser.CifContext ctx) {
    return ctx.sform().stream().map(this::visit).map(this::asStmt).toList();
  }

  @Override
  public Expr visitCompare(CppParser.CompareContext ctx) {
    Expr expr = asExpr(visit(ctx.lineOp(0)));

    for (int i = 1; i < ctx.lineOp().size(); i++) {
      // 2*i-1 -> 1,3,5,7...
      String op = ctx.getChild(2 * i - 1).getText();
      Expr right = asExpr(visit(ctx.lineOp(i)));
      switch (op) {
        case "<" -> expr = new LessThanExpr(expr, right);
        case ">" -> expr = new GreaterThanExpr(expr, right);
        default -> throw new RuntimeException("Expected ['<', '>'] actual [" + op + "]");
      }
    }

    return expr;
  }

  @Override
  public Expr visitLineOp(CppParser.LineOpContext ctx) {
    Expr expr = asExpr(visit(ctx.term(0)));

    for (int i = 1; i < ctx.term().size(); i++) {
      // 2*i-1 -> 1,3,5,7...
      String op = ctx.getChild(2 * i - 1).getText();
      Expr right = asExpr(visit(ctx.term(i)));
      switch (op) {
        case "+" -> expr = new AddExpr(expr, right);
        case "-" -> expr = new SubExpr(expr, right);
        default -> throw new RuntimeException("Expected ['+', '-'] actual [" + op + "]");
      }
    }

    return expr;
  }

  @Override
  public Expr visitBoolLit(CppParser.BoolLitContext ctx) {
    boolean value = ctx.getText().equals("true");
    return new BoolLiteral(value);
  }

  @Override
  public Stmt visitIfStmt(CppParser.IfStmtContext ctx) {
    Expr cond = asExpr(visit(ctx.eform()));

    List<Stmt> thenStmts =
        ctx.blockStmt().sform().stream().map(this::visit).map(this::asStmt).toList();
    BlockStmt thenBlock = new BlockStmt(thenStmts);

    BlockStmt elseBlock = new BlockStmt(List.of());
    if (ctx.blockStmt() != null) {
      List<Stmt> elseStmts =
          ctx.elseb().blockStmt().sform().stream().map(this::visit).map(this::asStmt).toList();
      elseBlock = new BlockStmt(elseStmts);
    }

    return new IfStmt(cond, thenBlock, elseBlock);
  }

  @Override
  public Stmt visitWhileLoop(CppParser.WhileLoopContext ctx) {
    Expr cond = asExpr(visit(ctx.eform()));
    List<Stmt> stmts = ctx.blockStmt().sform().stream().map(this::visit).map(this::asStmt).toList();

    return new LoopStmt(cond, new BlockStmt(stmts));
  }

  @Override
  public Stmt visitForLoop(CppParser.ForLoopContext ctx) {
    String id0 = ctx.ID(0).getText();
    Type t = (Type) visit(ctx.type());
    Optional<Expr> init = Optional.of(asExpr(visit(ctx.exprStmt(0).eform())));
    VarDecl v = new VarDecl(id0, t, init);

    Expr cond = asExpr(visit(ctx.exprStmt(1).eform()));

    String id1 = ctx.ID(1).getText();
    Expr expr = asExpr(visit(ctx.eform()));
    Assignment a = new Assignment(id1, expr);

    List<Stmt> stmts =
        new ArrayList<>(
            ctx.blockStmt().sform().stream().map(this::visit).map(this::asStmt).toList());

    stmts.add(a);
    Stmt whileStmt = new LoopStmt(cond, new BlockStmt(stmts));

    List<Stmt> outerStmts = new ArrayList<>();
    outerStmts.add(v);
    outerStmts.add(whileStmt);

    return new BlockStmt(outerStmts);
  }

  @Override
  public Type visitType(CppParser.TypeContext ctx) {
    return switch (ctx.getText()) {
      case "bool" -> BuiltinType.BOOL;
      default -> super.visitType(ctx);
    };
  }
}
