package symbols;

import java.util.HashMap;
import java.util.Map;
import values.Value;

public record Env(Env parent, Map<String, Value> values) {

  public Env() {
    this(null);
  }

  public Env(Env parent) {
    this(parent, new HashMap<>());
  }

  public void define(String name, Value value) {
    values.put(name, value);
  }

  public Value get(String name, int depth) {
    Env env = envAtDepth(depth);
    return env.values.get(name);
  }

  public void assign(String name, Value value, int depth) {
    Env env = envAtDepth(depth);
    env.values.put(name, value);
  }

  private Env envAtDepth(int depth) {
    return (depth == 0) ? this : parent.envAtDepth(depth - 1);
  }
}
