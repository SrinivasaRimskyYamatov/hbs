package ast;

public class ForNode
    extends StatementNode {

    public StatementNode init;

    public ExpressionNode condition;

    public ExpressionNode update;

    public BlockNode body;

}
