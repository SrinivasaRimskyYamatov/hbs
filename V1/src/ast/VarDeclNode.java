package ast;

public class VarDeclNode
    extends StatementNode {

    public String name;

    public String type;

    public ExpressionNode value;

    public boolean isArray;

    public int arraySize;

}