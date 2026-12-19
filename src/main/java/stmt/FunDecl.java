package stmt;

import java.util.List;
import types.Type;

public record FunDecl(Type type, String name, List<VarDecl> params, BlockStmt body)
    implements Stmt {}
