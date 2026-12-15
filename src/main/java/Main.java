import interpreter.InterpreterCif;
import java.io.IOException;
import java.net.URISyntaxException;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import symbols.SemaInfo;
import symbols.nameResolver.NameResolverCif;
import symbols.typeChecker.TypeCheckerCif;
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
        for (int i = 0; i<6; i=i+1) {i;}
        //int i;
        //while (i<6) {i;i=i+1;}
        """;

    var input = CharStreams.fromString(source);
    var lexer = new CppLexer(input);
    var tokens = new CommonTokenStream(lexer);
    var parser = new CppParser(tokens);
    var parsetree = parser.cif();

    var astBuilder = new CppAstBuilderCif();
    var ast = astBuilder.visitCif(parsetree);

    SemaInfo sema = new SemaInfo();
    SemaInfo nr = new NameResolverCif().resolve(ast, sema);
    new TypeCheckerCif().check(ast, nr);

    Value result = new InterpreterCif().interpret(ast, nr);
    IO.println(result);
  }
}
