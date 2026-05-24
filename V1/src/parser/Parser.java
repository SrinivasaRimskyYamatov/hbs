package parser;

import java.util.*;
import ast.*;

public class Parser {

    private final List<Token> tokens;
    private int pos;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
    }

    private Token peek() { return tokens.get(pos); }
    private Token next() { return tokens.get(pos++); }
    private boolean check(TokenType type) { return peek().type == type; }

    private Token expect(TokenType type) {
        Token t = next();
        if (t.type != type) throw new RuntimeException("Expected " + type + " but got " + t.type);
        return t;
    }

    public ProgramNode parseProgram() {
        ProgramNode program = new ProgramNode();
        while (!check(TokenType.EOF)) {
            program.functions.add(parseFunction());
        }
        return program;
    }

    private FunctionNode parseFunction() {
        expect(TokenType.FUNC);
        FunctionNode fn = new FunctionNode();
        fn.name = expect(TokenType.IDENT).text;
        expect(TokenType.LPAREN);

        if (!check(TokenType.RPAREN)) {
            do {
                ParameterNode p = new ParameterNode();
                p.name = expect(TokenType.IDENT).text;
                expect(TokenType.COLON);
                p.type = expect(TokenType.IDENT).text;
                fn.parameters.add(p);
                if (check(TokenType.COMMA)) next(); else break;
            } while (true);
        }

        expect(TokenType.RPAREN);
        expect(TokenType.COLON);
        fn.returnType = expect(TokenType.IDENT).text;
        fn.body = parseBlock();
        return fn;
    }

    private BlockNode parseBlock() {
        expect(TokenType.LBRACE);
        BlockNode block = new BlockNode();
        while (!check(TokenType.RBRACE)) {
            block.statements.add(parseStatement());
        }
        expect(TokenType.RBRACE);
        return block;
    }

    private StatementNode parseStatement() {
        if (check(TokenType.LET)) return parseVarDecl();
        if (check(TokenType.IF)) return parseIf();
        if (check(TokenType.WHILE)) return parseWhile();
        if (check(TokenType.FOR)) return parseFor();
        if (check(TokenType.RETURN)) return parseReturn();

        ExpressionStatementNode stmt = new ExpressionStatementNode();
        stmt.expression = parseExpression();
        if (check(TokenType.SEMICOLON)) next();
        return stmt;
    }

    private VarDeclNode parseVarDecl() {
        expect(TokenType.LET);
        VarDeclNode node = new VarDeclNode();
        node.name = expect(TokenType.IDENT).text;
        expect(TokenType.COLON);
        node.type = expect(TokenType.IDENT).text;
        if (check(TokenType.LBRACKET)) {
            next();
            node.isArray = true;
            node.arraySize = Integer.parseInt(expect(TokenType.NUMBER).text);
            expect(TokenType.RBRACKET);
        }
        if (check(TokenType.ASSIGN)) {
            next();
            node.value = parseExpression();
        }
        if (check(TokenType.SEMICOLON)) next();
        return node;
    }

    private ReturnNode parseReturn() {
        expect(TokenType.RETURN);
        ReturnNode node = new ReturnNode();
        if (!check(TokenType.SEMICOLON)) node.value = parseExpression();
        if (check(TokenType.SEMICOLON)) next();
        return node;
    }

    private IfNode parseIf() {
        expect(TokenType.IF); expect(TokenType.LPAREN);
        IfNode node = new IfNode();
        node.condition = parseExpression();
        expect(TokenType.RPAREN);
        node.thenBlock = parseBlock();
        if (check(TokenType.ELSE)) { next(); node.elseBlock = parseBlock(); }
        return node;
    }

    private WhileNode parseWhile() {
        expect(TokenType.WHILE); expect(TokenType.LPAREN);
        WhileNode node = new WhileNode();
        node.condition = parseExpression();
        expect(TokenType.RPAREN);
        node.body = parseBlock();
        return node;
    }

    private ForNode parseFor() {
        expect(TokenType.FOR); expect(TokenType.LPAREN);
        ForNode node = new ForNode();
        if (check(TokenType.LET)) node.init = parseVarDecl();
        node.condition = parseExpression();
        expect(TokenType.SEMICOLON);
        node.update = parseExpression();
        expect(TokenType.RPAREN);
        node.body = parseBlock();
        return node;
    }

    public ExpressionNode parseExpression() {
        return parseAssignment();
    }

private ExpressionNode parseAssignment() {
    ExpressionNode left = parseEquality();

    if (check(TokenType.ASSIGN)) {
        next(); // =

        ExpressionNode value = parseExpression();

        if (left instanceof IdentifierNode id) {
            AssignNode node = new AssignNode();
            node.name = id.name;
            node.value = value;
            return node;
        }
        else if (left instanceof ArrayAccessNode arr) {
            AssignNode node = new AssignNode();
            node.name = arr.name;
            node.index = arr.index;   // ← ここが重要！
            node.value = value;
            return node;
        }

        throw new RuntimeException("invalid assignment");
    }

    return left;
}
    private ExpressionNode parseEquality() {
        ExpressionNode expr = parseComparison();
        while (check(TokenType.EQ)) {
            Token op = next();
            BinaryNode node = new BinaryNode();
            node.operator = op.text;
            node.left = expr;
            node.right = parseComparison();
            expr = node;
        }
        return expr;
    }

    private ExpressionNode parseComparison() {
        ExpressionNode expr = parseTerm();
        while (check(TokenType.LT) || check(TokenType.GT)) {
            Token op = next();
            BinaryNode node = new BinaryNode();
            node.operator = op.text;
            node.left = expr;
            node.right = parseTerm();
            expr = node;
        }
        return expr;
    }

    private ExpressionNode parseTerm() {
        ExpressionNode expr = parseFactor();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            Token op = next();
            BinaryNode node = new BinaryNode();
            node.operator = op.text;
            node.left = expr;
            node.right = parseFactor();
            expr = node;
        }
        return expr;
    }

    private ExpressionNode parseFactor() {
        ExpressionNode expr = parsePrimary();
        while (check(TokenType.STAR) || check(TokenType.SLASH)) {
            Token op = next();
            BinaryNode node = new BinaryNode();
            node.operator = op.text;
            node.left = expr;
            node.right = parsePrimary();
            expr = node;
        }
        return expr;
    }

    private ExpressionNode parsePrimary() {
        if (check(TokenType.NUMBER)) {
            NumberNode node = new NumberNode();
            node.value = next().text;
            return node;
        }
        if (check(TokenType.STRING)) {
            StringNode node = new StringNode();
            node.value = next().text;
            return node;
        }
        if (check(TokenType.IDENT)) {
            String name = next().text;
            while (check(TokenType.DOT)) {
                next();
                name += "." + expect(TokenType.IDENT).text;
            }

            if (check(TokenType.LBRACKET)) {
                next();
                ArrayAccessNode node = new ArrayAccessNode();
                node.name = name;
                node.index = parseExpression();
                expect(TokenType.RBRACKET);
                return node;
            }

            if (check(TokenType.LPAREN)) {
                next();
                CallNode call = new CallNode();
                call.name = name;
                while (!check(TokenType.RPAREN)) {
                    call.args.add(parseExpression());
                    if (check(TokenType.COMMA)) next(); else break;
                }
                expect(TokenType.RPAREN);
                return call;
            }

            IdentifierNode id = new IdentifierNode();
            id.name = name;
            return id;
        }

        if (check(TokenType.LPAREN)) {
            next();
            ExpressionNode expr = parseExpression();
            expect(TokenType.RPAREN);
            return expr;
        }

        throw new RuntimeException("unexpected token: " + peek());
    }
}