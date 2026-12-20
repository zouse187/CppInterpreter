import builtinFunctions.BuiltinFunDef;
import builtinFunctions.Builtins;
import interpreter.InterpreterCfun;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import symbols.SemaInfo;
import symbols.nameResolver.NameResolverCfun;
import symbols.typeChecker.TypeCheckerCfun;
import values.Value;

public class Main {
  static void main(String... args) throws IOException, URISyntaxException {
    /*String source = "-(1 + 2) * 3";

    List<Token> tokens = new CexprLexer().scan(source);
    Expr ast = new CexprParser().parse(tokens);

    Value result = new InterpreterCexpr().eval(ast);
    IO.println(result);*/

    String source =
        """
        int add(int a, int b) {
          int x = func(a);
          return x+b;
        }

        int func(int a) {
          return a;
        }

        for (int i = 1; i < 6; i=i+1) {
          if (i == 3) {
            println_int(add(1, 5));
          }
          else {
            println_int(add(3, 2));
          }
        }
        """;

    var input = CharStreams.fromString(source);
    var lexer = new CppLexer(input);
    var tokens = new CommonTokenStream(lexer);
    var parser = new CppParser(tokens);
    var parsetree = parser.cfun();

    var astBuilder = new CppAstBuilderCfun();
    var ast = astBuilder.visitCfun(parsetree);

    List<BuiltinFunDef> builtinFun = new ArrayList<>();
    builtinFun.add(Builtins.PRINT_INT);
    builtinFun.add(Builtins.PRINTLN_INT);

    SemaInfo sema = new SemaInfo().preloadFun(builtinFun);
    new NameResolverCfun().resolve(ast, sema);
    new TypeCheckerCfun().check(ast, sema);

    Value result = new InterpreterCfun().interpret(ast, sema);
    IO.println(result);
  }
}
