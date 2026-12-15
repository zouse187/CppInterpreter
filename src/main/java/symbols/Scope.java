package symbols;

import java.util.HashMap;
import java.util.Map;
import stmt.Stmt;

public record Scope(Scope parent, Map<String, Stmt> symbols) {

  public Scope() {
    this(null);
  }

  public Scope(Scope enclosing) {
    this(enclosing, new HashMap<>());
  }

  public void bind(String name, Stmt symbol) {
    if (symbols.containsKey(name)) throw new RuntimeException("name already defined");
    symbols.put(name, symbol);
  }

  public Resolution resolve(String name) {
    return resolve(name, 0);
  }

  // public Resolution resolve(VarExpr name) { return resolve(name.name(), 0); }

  public Resolution resolve(String name, int depth) {
    if (symbols.containsKey(name)) return new Resolution(symbols.get(name), depth);
    if (parent != null) return parent.resolve(name, depth + 1);
    throw new RuntimeException("undefined name: " + name);
  }
}
