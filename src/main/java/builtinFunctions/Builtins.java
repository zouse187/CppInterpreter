package builtinFunctions;

import java.util.List;
import types.BuiltinType;
import values.UnitVal;
import values.Value;

public class Builtins {
  public static BuiltinFunDef PRINT_INT =
      new BuiltinFunDef(
          "print_int",
          BuiltinType.VOID,
          List.of(BuiltinType.INT),
          args -> {
            int x = Value.asInt(args.getFirst());
            IO.print(x);
            return UnitVal.UNIT;
          });
}
