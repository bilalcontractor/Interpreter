import java.util.List;


public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Expr expression() {
        return equality();
    }

    private Expr equality() {
        Expr expr = relational();


    }

    private Expr relational() {

    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type))
        }
    } 

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    } 

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }
}