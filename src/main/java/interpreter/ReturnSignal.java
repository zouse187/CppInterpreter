package interpreter;

import values.Value;

public class ReturnSignal extends RuntimeException {
  private Value value;

  public ReturnSignal(Value val) {
    value = val;
  }

  public Value value() {
    return value;
  }
}
