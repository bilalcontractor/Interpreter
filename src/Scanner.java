import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
 

public class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private final Map<String, TokenType> keywords;
    private int start = 0;
    private int current = 0;
    private int line = 1;


    public Scanner (String source) {
        this.source = source;

        keywords = new HashMap<>();
        keywords.put("class",  TokenType.CLASS);
        keywords.put("else",   TokenType.ELSE);
        keywords.put("false",  TokenType.FALSE);
        keywords.put("for",    TokenType.FOR);
        keywords.put("fun",    TokenType.FUN);
        keywords.put("if",     TokenType.IF);
        keywords.put("nil",    TokenType.NIL);
        keywords.put("print",  TokenType.PRINT);
        keywords.put("return", TokenType.RETURN);
        keywords.put("super",  TokenType.SUPER);
        keywords.put("this",   TokenType.THIS);
        keywords.put("true",   TokenType.TRUE);
        keywords.put("var",    TokenType.VAR);
        keywords.put("while",  TokenType.WHILE);
    }

    List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens;
    }

    private void scanToken() {
        char c = advance();

        switch (c) {
            case '(': addToken(TokenType.LEFT_PAREN); break;
            case ')': addToken(TokenType.RIGHT_PAREN); break;
            case '{': addToken(TokenType.LEFT_BRACE); break;
            case '}': addToken(TokenType.RIGHT_BRACE); break;
            case ',': addToken(TokenType.COMMA); break;
            case '.': addToken(TokenType.DOT); break;
            case '-': addToken(TokenType.MINUS); break;
            case '+': addToken(TokenType.PLUS); break;
            case ';': addToken(TokenType.SEMMICOLON); break;
            case '*': addToken(TokenType.STAR); break;
            case '?': addToken(TokenType.QUESTION); break;
            case ':': addToken(TokenType.COLON); break;

            case '!':
                addToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                break;
            case '=':
                addToken(match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
                break;
            case '<':
                addToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                break;
            case '>':
                addToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                break;
            case '&':
                if (match('&')) addToken(TokenType.AND);
                else Lox.error(line, "Unexpected character '&'; did you mean '&&'?");
                break;
            case '|':
                if (match('|')) addToken(TokenType.OR);
                else Lox.error(line, "Unexpected character '|'; did you mean '||'?");
                break;

            case '/':
                // Comments. Go through full comment until new line. 
                if (match('/')) {
                    while (peek() != '\n' && !isAtEnd())
                        advance();
                }
                else if (match('*')) { // Block comments
                    while (!(peek() == '*' && peek(1) == '/') && !isAtEnd()) {
                        if (peek() == '\n') line++;
                        advance();
                    }
                    if (isAtEnd()) {
                        Lox.error(line, "Unterminated comment");
                        break;
                    }
                    advance();
                    advance();
                }
                else {
                    addToken(TokenType.SLASH);
                }
                break;
            case '\n': line++; break;
            case ' ': break;
            case '\r': break;
            case '\t': break;
            case '"': string(); break;


            default: 
                if (isDigit(c)) {
                    number();
                } 
                else if (isAlpha(c)) {
                    identifier();
                }
                
                else {
                    Lox.error(line, "Unexpected character");
                    break;
                }

        }
    }

    // Consume the longest run of identifier chars, then look it up in the
    // keyword table; reserved words get their own type, the rest are identifiers.
    private void identifier() {
        while (isAlpha(peek()) || isDigit(peek())) advance();

        String text = source.substring(start, current);
        TokenType type = keywords.get(text);
        if (type == null) {
            type = TokenType.IDENTIFIER;
        }
        addToken(type);
    }

    private boolean isAlpha(char c) {
        return ((c >= 'a' && c <= 'z') ||
            (c >= 'A' && c <= 'Z') || 
             c == '_'); 
    }

    private boolean isDigit(char c) {
        return (c >= '0' && c <= '9');
    }

    private void number() {
        while (isDigit(peek()) && !isAtEnd()) {
            advance();
        }

        // Only treat '.' as a decimal point when a digit follows it, so a
        // trailing dot isn't consumed as part of the number.
        if (peek() == '.' && isDigit(peek(1))) {
            advance();

            while (isDigit(peek()) && !isAtEnd()) {
                advance();
            }
        }
        double number = Double.parseDouble(source.substring(start, current));
        addToken(TokenType.NUMBER, number);
    }

    private void string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++;
            advance();
        }

        if (isAtEnd()) {
            Lox.error(line, "Unterminated String");
            return;
        }
        advance();
        String text = source.substring(start + 1, current - 1);
        addToken(TokenType.STRING, text);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private char peek(int offset) {
        if (current + offset >= source.length()) return '\0';
        return source.charAt(current + offset);
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    } 

    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (peek() != expected) return false;

        current++;
        return true;
    } 

    private char advance() {
        return source.charAt(current++);
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }
}
