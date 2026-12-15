import expr.Expr;
import expr.VarExpr;
import java.util.List;
import java.util.Optional;
import stmt.*;
import types.BuiltinType;
import types.Type;

public class CppAstBuilderCvar extends CppAstBuilderCexpr {
  @Override
  public Expr visitVarExpr(CppParser.VarExprContext ctx) {
    return new VarExpr(ctx.ID().getText());
  }

  @Override
  public List<Stmt> visitCvar(CppParser.CvarContext ctx) {
    return ctx.sform().stream().map(this::visit).map(this::asStmt).toList();
  }

  @Override
  public Stmt visitExprStmt(CppParser.ExprStmtContext ctx) {
    Expr expr = asExpr(visit(ctx.eform()));
    return new ExprStmt(expr);
  }

  @Override
  public Stmt visitVarDecl(CppParser.VarDeclContext ctx) {
    Type t = (Type) visit(ctx.type());
    String name = ctx.ID().getText();
    Optional<Expr> init;
    if (ctx.eform() == null) {
      init = Optional.empty();
    } else {
      Expr expr = asExpr(visit(ctx.eform()));
      init = Optional.of(expr);
    }
    return new VarDecl(name, t, init);
  }

  @Override
  public Stmt visitAssignment(CppParser.AssignmentContext ctx) {
    String name = ctx.ID().getText();
    Expr expr = asExpr(visit(ctx.eform()));
    return new Assignment(name, expr);
  }

  @Override
  public Stmt visitBlockStmt(CppParser.BlockStmtContext ctx) {
    List<Stmt> stmts = ctx.sform().stream().map(this::visit).map(this::asStmt).toList();
    return new BlockStmt(stmts);
  }

  @Override
  public Type visitType(CppParser.TypeContext ctx) {
    return switch (ctx.getText()) {
      case "int" -> BuiltinType.INT;
      default -> throw new RuntimeException("unexpected type");
    };
  }

  /*public Stmt asStmt(Object o) {
    if (o instanceof Stmt) {
      return (Stmt) o;
    }
    throw new RuntimeException("Stmt expected");
  }*/

  public Stmt asStmt(Object o) {
    if (o instanceof Stmt s) return s;
    throw new RuntimeException("Stmt expected");
  }
}
