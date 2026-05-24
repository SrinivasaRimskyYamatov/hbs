package parser;

import java.util.ArrayList;
import java.util.List;

public class Lexer {

    private final String src;

    private int pos;

    public Lexer(String src) {

        this.src = src;
        this.pos = 0;

    }

    private boolean eof() {

        return pos >= src.length();
    }

    private char peek() {

        if(eof())
            return '\0';

        return src.charAt(pos);
    }

    private char next() {

        char c = peek();

        pos++;

        return c;
    }

    private boolean isAlpha(
        char c
    ) {

        return Character.isLetter(c)
            || c == '_';
    }

    private boolean isDigit(
        char c
    ) {

        return Character.isDigit(c);
    }

    public List<Token> tokenize() {

        List<Token> tokens =
            new ArrayList<>();

        while(!eof()) {

            char c = peek();

            if(
                Character.isWhitespace(c)
            ) {

                next();

                continue;
            }

            if(isAlpha(c)) {

                StringBuilder sb =
                    new StringBuilder();

                while(
                    isAlpha(peek())
                    ||
                    isDigit(peek())
                ) {

                    sb.append(
                        next()
                    );
                }

                String word =
                    sb.toString();

                switch(word) {
case "[":

    tokens.add(
        new Token(
            TokenType.LBRACKET,
            "["
        )
    );

    break;

case "]":

    tokens.add(
        new Token(
            TokenType.RBRACKET,
            "]"
        )
    );

    break;
                    case "func":
                        tokens.add(
                            new Token(
                                TokenType.FUNC,
                                word
                            )
                        );
                        break;

                    case "let":
                        tokens.add(
                            new Token(
                                TokenType.LET,
                                word
                            )
                        );
                        break;

                    case "return":
                        tokens.add(
                            new Token(
                                TokenType.RETURN,
                                word
                            )
                        );
                        break;

                    case "if":
                        tokens.add(
                            new Token(
                                TokenType.IF,
                                word
                            )
                        );
                        break;

                    case "else":
                        tokens.add(
                            new Token(
                                TokenType.ELSE,
                                word
                            )
                        );
                        break;

                    case "while":
                        tokens.add(
                            new Token(
                                TokenType.WHILE,
                                word
                            )
                        );
                        break;

                    case "for":
                        tokens.add(
                            new Token(
                                TokenType.FOR,
                                word
                            )
                        );
                        break;

                    case "true":
                        tokens.add(
                            new Token(
                                TokenType.TRUE,
                                word
                            )
                        );
                        break;

                    case "false":
                        tokens.add(
                            new Token(
                                TokenType.FALSE,
                                word
                            )
                        );
                        break;

                    case "null":
                        tokens.add(
                            new Token(
                                TokenType.NULL,
                                word
                            )
                        );
                        break;

                    default:

                        tokens.add(
                            new Token(
                                TokenType.IDENT,
                                word
                            )
                        );
                }

                continue;
            }

            if(isDigit(c)) {

                StringBuilder sb =
                    new StringBuilder();

                while(
                    isDigit(peek())
                ) {

                    sb.append(
                        next()
                    );
                }

                tokens.add(
                    new Token(
                        TokenType.NUMBER,
                        sb.toString()
                    )
                );

                continue;
            }

            if(c == '"') {

                next();

                StringBuilder sb =
                    new StringBuilder();

                while(
                    !eof()
                    &&
                    peek() != '"'
                ) {

                    sb.append(
                        next()
                    );
                }

                if(peek() == '"')
                    next();

                tokens.add(
                    new Token(
                        TokenType.STRING,
                        sb.toString()
                    )
                );

                continue;
            }

            switch(next()) {
                case '[':
                    tokens.add(new Token(TokenType.LBRACKET, "["));
                    break;

                case ']':
                    tokens.add(new Token(TokenType.RBRACKET, "]"));
                    break;
                case '(':
                    tokens.add(
                        new Token(
                            TokenType.LPAREN,
                            "("
                        )
                    );
                    break;

                case ')':
                    tokens.add(
                        new Token(
                            TokenType.RPAREN,
                            ")"
                        )
                    );
                    break;

                case '{':
                    tokens.add(
                        new Token(
                            TokenType.LBRACE,
                            "{"
                        )
                    );
                    break;

                case '}':
                    tokens.add(
                        new Token(
                            TokenType.RBRACE,
                            "}"
                        )
                    );
                    break;

                case ':':
                    tokens.add(
                        new Token(
                            TokenType.COLON,
                            ":"
                        )
                    );
                    break;

                case ',':
                    tokens.add(
                        new Token(
                            TokenType.COMMA,
                            ","
                        )
                    );
                    break;

                case ';':
                    tokens.add(
                        new Token(
                            TokenType.SEMICOLON,
                            ";"
                        )
                    );
                    break;

                case '.':
                    tokens.add(
                        new Token(
                            TokenType.DOT,
                            "."
                        )
                    );
                    break;

                case '+':
                    tokens.add(
                        new Token(
                            TokenType.PLUS,
                            "+"
                        )
                    );
                    break;

                case '-':
                    tokens.add(
                        new Token(
                            TokenType.MINUS,
                            "-"
                        )
                    );
                    break;

                case '*':
                    tokens.add(
                        new Token(
                            TokenType.STAR,
                            "*"
                        )
                    );
                    break;

                case '/':
                    tokens.add(
                        new Token(
                            TokenType.SLASH,
                            "/"
                        )
                    );
                    break;

                case '%':
                    tokens.add(
                        new Token(
                            TokenType.MOD,
                            "%"
                        )
                    );
                    break;

                case '=':

                    if(
                        !eof()
                        &&
                        peek() == '='
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.EQ,
                                "=="
                            )
                        );
                    }
                    else {

                        tokens.add(
                            new Token(
                                TokenType.ASSIGN,
                                "="
                            )
                        );
                    }

                    break;

                case '!':

                    if(
                        !eof()
                        &&
                        peek() == '='
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.NE,
                                "!="
                            )
                        );
                    }
                    else {

                        tokens.add(
                            new Token(
                                TokenType.NOT,
                                "!"
                            )
                        );
                    }

                    break;

                case '<':

                    if(
                        !eof()
                        &&
                        peek() == '='
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.LE,
                                "<="
                            )
                        );
                    }
                    else {

                        tokens.add(
                            new Token(
                                TokenType.LT,
                                "<"
                            )
                        );
                    }

                    break;

                case '>':

                    if(
                        !eof()
                        &&
                        peek() == '='
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.GE,
                                ">="
                            )
                        );
                    }
                    else {

                        tokens.add(
                            new Token(
                                TokenType.GT,
                                ">"
                            )
                        );
                    }

                    break;

                case '&':

                    if(
                        !eof()
                        &&
                        peek() == '&'
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.AND,
                                "&&"
                            )
                        );
                    }

                    break;

                case '|':

                    if(
                        !eof()
                        &&
                        peek() == '|'
                    ) {

                        next();

                        tokens.add(
                            new Token(
                                TokenType.OR,
                                "||"
                            )
                        );
                    }

                    break;
            }
        }

        tokens.add(
            new Token(
                TokenType.EOF,
                ""
            )
        );

        return tokens;
    }
}
