package ast;

public class AssignNode extends ExpressionNode {
    public String name;
    public ExpressionNode index;   // ← 追加（配列の場合）
    public ExpressionNode value;

    public AssignNode() {
        this.index = null;  // 通常の変数代入の場合は null
    }
}