import expr.CallExpr;
import expr.Expr;
import java.util.List;
import java.util.Optional;
import stmt.*;
import types.BuiltinType;
import types.Type;

public class CppAstBuilderCfun extends CppAstBuilderCif {
  @Override
  public List<Stmt> visitCfun(CppParser.CfunContext ctx) {
    return ctx.sform().stream().map(this::visit).map(this::asStmt).toList();
  }

  @Override
  public Expr visitFunCall(CppParser.FunCallContext ctx) {
    Expr name = asExpr(visit(ctx.eform(0)));
    List<Expr> args = ctx.eform().stream().skip(1).map(this::visit).map(this::asExpr).toList();

    return new CallExpr(name, args);
  }

  @Override
  public Stmt visitFunDecl(CppParser.FunDeclContext ctx) {
    Type t = (Type) visit(ctx.type());
    String name = ctx.ID().getText();
    List<VarDecl> params = ctx.param().stream().map(this::visit).map(this::asVarDecl).toList();
    List<Stmt> stmts = ctx.blockStmt().sform().stream().map(this::visit).map(this::asStmt).toList();
    BlockStmt body = new BlockStmt(stmts);

    return new FunDecl(t, name, params, body);
  }

  @Override
  public Stmt visitParam(CppParser.ParamContext ctx) {
    Type t = (Type) visit(ctx.type());
    String name = ctx.ID().getText();
    Optional<Expr> init;
    if (ctx.eform() == null) {
      init = Optional.empty();
    } else {
      Expr expr = asExpr(visit(ctx.eform()));
      init = Optional.of(expr);
    }
    return new VarDecl(t, name, init);
  }

  @Override
  public Stmt visitReturnStmt(CppParser.ReturnStmtContext ctx) {
    Expr expr = asExpr(visit(ctx.eform()));
    return new ReturnStmt(expr);
  }

  @Override
  public Type visitType(CppParser.TypeContext ctx) {
    return switch (ctx.getText()) {
      case "void" -> BuiltinType.VOID;
      default -> super.visitType(ctx);
    };
  }

  public VarDecl asVarDecl(Object o) {
    if (o instanceof VarDecl v) return v;
    throw new RuntimeException("VarDecl expected");
  }
}
