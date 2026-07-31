package ifstatement;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Command line driver for the if-statement compiler.
 * Reads a source file, prints the token stream, attempts to parse it,
 * and reports whether the input is a valid member of the language.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: java -jar if-statement-compiler-automata.jar <input-file>");
            System.exit(2);
        }

        Path inputPath = Path.of(args[0]);
        CharStream input = CharStreams.fromPath(inputPath);

        IfStatementLexer lexer = new IfStatementLexer(input);
        List<String> lexerErrors = new ArrayList<>();
        lexer.removeErrorListeners();
        lexer.addErrorListener(new CollectingErrorListener(lexerErrors));

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();

        System.out.println("Input: " + inputPath.getFileName());
        System.out.println();
        System.out.println("Tokens:");
        printTokens(tokens, lexer);
        System.out.println();

        tokens.seek(0);
        IfStatementParser parser = new IfStatementParser(tokens);
        List<String> parserErrors = new ArrayList<>();
        parser.removeErrorListeners();
        parser.addErrorListener(new CollectingErrorListener(parserErrors));

        ParseTree tree = parser.program();

        List<String> allErrors = new ArrayList<>();
        allErrors.addAll(lexerErrors);
        allErrors.addAll(parserErrors);

        if (allErrors.isEmpty()) {
            System.out.println("Parse Tree:");
            System.out.println(tree.toStringTree(parser));
            System.out.println();
            System.out.println("Result: ACCEPTED");
        } else {
            System.out.println("Errors:");
            for (String error : allErrors) {
                System.out.println("  " + error);
            }
            System.out.println();
            System.out.println("Result: REJECTED");
            System.exit(1);
        }
    }

    private static void printTokens(CommonTokenStream tokens, IfStatementLexer lexer) {
        int index = 0;
        for (Token token : tokens.getTokens()) {
            String name;
            if (token.getType() == Token.EOF) {
                name = "EOF";
            } else {
                name = lexer.getVocabulary().getSymbolicName(token.getType());
            }
            System.out.printf("[@%d] %-8s -> '%s'%n", index, name,
                    token.getType() == Token.EOF ? "<EOF>" : token.getText());
            index++;
        }
    }

    private static final class CollectingErrorListener extends BaseErrorListener {
        private final List<String> errors;

        private CollectingErrorListener(List<String> errors) {
            this.errors = errors;
        }

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
                                 int charPositionInLine, String msg, RecognitionException e) {
            errors.add("line " + line + ":" + charPositionInLine + " " + msg);
        }
    }
}
