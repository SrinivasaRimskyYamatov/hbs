package ast;

public class IfNode
    extends StatementNode {

    public ExpressionNode condition;

    public BlockNode thenBlock;

    public BlockNode elseBlock;

}
