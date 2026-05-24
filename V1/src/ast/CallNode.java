package ast;

import java.util.ArrayList;
import java.util.List;

public class CallNode
    extends ExpressionNode {

    public String name;

    public List<ExpressionNode> args;

    public CallNode() {

        args =
            new ArrayList<>();

    }
}
