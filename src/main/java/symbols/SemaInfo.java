package symbols;

import expr.Expr;
import java.util.IdentityHashMap;
import java.util.Map;
import stmt.Assignment;
import stmt.Stmt;
import types.Type;

public class SemaInfo {
  public Map<Stmt, Scope> symbols = new IdentityHashMap<>();
  public Map<Expr, Resolution> decls = new IdentityHashMap<>();
  public Map<Assignment, Resolution> assignments = new IdentityHashMap<>();

  public Map<Expr, Type> types = new IdentityHashMap<>();

  public Scope globalScope = new Scope();
  public Env globalEnv = new Env();
}
