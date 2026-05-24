package ast;

import java.util.ArrayList;
import java.util.List;

public class ProgramNode extends Node {

    public List<FunctionNode> functions;

    public ProgramNode() {

        functions =
            new ArrayList<>();

    }
}
