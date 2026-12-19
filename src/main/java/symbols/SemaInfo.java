package symbols;

import builtinFunctions.BuiltinFunDef;
import expr.Expr;
import java.util.IdentityHashMap;
import java.util.Map;
import stmt.Assignment;
import stmt.FunDecl;
import stmt.Stmt;
import types.Type;
import values.Callable;

public class SemaInfo {
  public Scope globalScope = new Scope();
  public Env globalEnv = new Env();

  public Map<Stmt, Scope> symbols = new IdentityHashMap<>();
  public Map<Expr, Resolution> decls = new IdentityHashMap<>();
  public Map<Assignment, Resolution> assignments = new IdentityHashMap<>();

  public Map<Expr, Type> types = new IdentityHashMap<>();

  public SemaInfo preloadFun(BuiltinFunDef function) {
    FunDecl decl = function.toFunDecl();
    Callable value = function.toCallable();

    globalScope.bind(function.name(), decl);
    globalEnv.define(function.name(), value);

    return this;
  }
}
