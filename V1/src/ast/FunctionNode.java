package ast;

import java.util.ArrayList;
import java.util.List;

public class FunctionNode
    extends Node {

    public String name;

    public String returnType;

    public List<ParameterNode> parameters;

    public BlockNode body;

    public FunctionNode() {

        parameters =
            new ArrayList<>();

    }
}