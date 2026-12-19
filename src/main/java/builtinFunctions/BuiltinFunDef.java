package builtinFunctions;

import java.util.List;
import java.util.Optional;
import stmt.BlockStmt;
import stmt.FunDecl;
import stmt.VarDecl;
import types.Type;
import values.Callable;
import values.NativeFunVal;

public record BuiltinFunDef(String name, Type type, List<Type> params, NativeFunVal impl) {

  public FunDecl toFunDecl() {
    List<VarDecl> p = params.stream().map(t -> new VarDecl(t, "", Optional.empty())).toList();
    BlockStmt b = new BlockStmt(List.of());
    return new FunDecl(type, name, p, b);
  }

  public Callable toCallable() {
    return impl();
  }
}
