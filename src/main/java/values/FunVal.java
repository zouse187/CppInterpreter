package values;

import java.util.List;
import stmt.BlockStmt;
import stmt.VarDecl;
import symbols.Env;

public record FunVal(List<VarDecl> params, BlockStmt body, Env env) implements Callable {}
