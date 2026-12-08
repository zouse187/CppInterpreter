import interpreter.InterpreterCvar;
import java.io.IOException;
import java.net.URISyntaxException;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import symbols.NameResolverCvar;
import symbols.SemaInfo;
import values.Value;

public class Main {
  static void main(String... args) throws IOException, URISyntaxException {
    /*String source = "-(1 + 2) * 3";

    List<Token> tokens = new CexprLexer().scan(source);
    Expr ast = new CexprParser().parse(tokens);

    Value result = new InterpreterCexpr().eval(ast);
    IO.println(result);*/

    String antlrSource =
        """
        int x;
        {
            int y = 2;
            //x + 1;
            {
              int x = 7;
              //x + z;
            }
            x + y;

        }
        """;

    var input = CharStreams.fromString(antlrSource);
    var lexer = new CppLexer(input);
    var tokens = new CommonTokenStream(lexer);
    var parser = new CppParser(tokens);
    var parsetree = parser.cvar();

    var astBuilder = new CppAstBuilderCvar();
    var ast = astBuilder.visitCvar(parsetree);

    SemaInfo sema = new SemaInfo();
    new NameResolverCvar().resolve(ast, sema);

    Value result = new InterpreterCvar().interpret(ast, sema);
    IO.println(result);
  }
}
