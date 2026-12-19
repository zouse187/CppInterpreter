package values;

import java.util.List;

public interface NativeFunVal extends Callable {
  Value apply(List<Value> args);
}
