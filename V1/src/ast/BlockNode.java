package ast;

import java.util.ArrayList;
import java.util.List;

public class BlockNode
    extends StatementNode {

    public List<StatementNode> statements;

    public BlockNode() {

        statements =
            new ArrayList<>();

    }
}
