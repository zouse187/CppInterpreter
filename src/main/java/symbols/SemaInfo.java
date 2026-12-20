package symbols;

import builtinFunctions.BuiltinFunDef;
import expr.Expr;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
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

  public SemaInfo preloadFun(List<BuiltinFunDef> function) {
    String name; FunDecl decl; Callable value;

    for (BuiltinFunDef f : function) {
      name = f.name();
      decl = f.toFunDecl();
      value = f.toCallable();
      globalScope.bind(name, decl);
      globalEnv.define(name, value);
    }

    return this;
  }
}
