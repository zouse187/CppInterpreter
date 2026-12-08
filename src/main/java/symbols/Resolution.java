package symbols;

import stmt.Stmt;

public record Resolution(Stmt decl, int depth) {}
