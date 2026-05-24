package parser;

public enum TokenType {

    FUNC,
    LET,
    RETURN,

    LBRACKET,
    RBRACKET,

    IF,
    ELSE,
    WHILE,
    FOR,

    TRUE,
    FALSE,
    NULL,

    IDENT,
    NUMBER,
    STRING,

    LPAREN,
    RPAREN,

    LBRACE,
    RBRACE,

    COLON,
    COMMA,
    SEMICOLON,

    DOT,

    ASSIGN,

    PLUS,
    MINUS,
    STAR,
    SLASH,
    MOD,

    EQ,
    NE,

    LT,
    GT,
    LE,
    GE,

    AND,
    OR,
    NOT,

    EOF
}
