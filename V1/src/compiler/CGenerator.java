package compiler;
import ast.*;

public class CGenerator {
    private StringBuilder out;
    private int indent;

    public String generate(ProgramNode program) {
        out = new StringBuilder();
        indent = 0;
        emit("#include \"stdlibc.h\"");
        emit("#include \"apilib.h\"");
        emit("");

        for (FunctionNode fn : program.functions) {
            generateFunction(fn);
            emit("");
        }
        return out.toString();
    }

    private void emit(String text) {
        for (int i = 0; i < indent; i++) {
            out.append("    ");
        }
        out.append(text).append("\n");
    }

    private String mapFunction(String name) {
        switch(name) {
            case "std_sprintf": return "_sprintf";
            case "std_to_dec_asc": return "_to_dec_asc";
            case "std_to_hex_asc": return "_to_hex_asc";
            case "std_ndigit": return "_ndigit";
            case "std_upow": return "_upow";
            case "std_iscapital": return "_iscapital";
            case "std_atoi": return "_atoi";
            case "std_isdigit": return "_isdigit";
            case "std_memcpy": return "_memcpy";
            case "std_memset": return "_memset";
            case "std_strcmp": return "_strcmp";
            case "std_strncmp": return "_strncmp";
            case "std_strlen": return "_strlen";
            case "std_strtol": return "_strtol";
            case "std_rand_seed": return "_rand_seed";
            case "std_rand": return "_rand";
            default: return name;
        }
    }

    private String mapType(String type) {
        switch(type){
            case "Int": return "int";
            case "Void": return "void";
            case "String": return "char *";
            case "Bool": return "int";
            default: return type;
        }
    }

    private void generateFunction(FunctionNode fn) {
        String name = fn.name.equals("main") ? "HariMain" : fn.name;
        StringBuilder params = new StringBuilder();
        for (int i = 0; i < fn.parameters.size(); i++) {
            ParameterNode p = fn.parameters.get(i);
            if (i > 0) params.append(", ");
            params.append(mapType(p.type)).append(" ").append(p.name);
        }
        if (params.length() == 0) params.append("void");

        emit(mapType(fn.returnType) + " " + name + "(" + params + ")");
        emit("{");
        indent++;
        generateBlock(fn.body);
        indent--;
        emit("}");
    }

    private void generateBlock(BlockNode block) {
        for (StatementNode stmt : block.statements) {
            generateStatement(stmt);
        }
    }

    private void generateStatement(StatementNode stmt) {
        if (stmt instanceof VarDeclNode) {
            generateVarDecl((VarDeclNode) stmt);
            return;
        }
        if (stmt instanceof ReturnNode) {
            generateReturn((ReturnNode) stmt);
            return;
        }
        if (stmt instanceof IfNode) { generateIf((IfNode) stmt); return; }
        if (stmt instanceof WhileNode) { generateWhile((WhileNode) stmt); return; }
        if (stmt instanceof ForNode) { generateFor((ForNode) stmt); return; }

        if (stmt instanceof ExpressionStatementNode e) {
            String exprStr = generateExpression(e.expression);
            if (!exprStr.isEmpty()) {
                emit(exprStr + ";");
            }
        }
    }

    private void generateVarDecl(VarDeclNode node) {
        if (node.isArray) {
            if (node.type.equals("String")) {
                emit("char " + node.name + "[" + node.arraySize + "];");
                return;
            }
            emit(mapType(node.type) + " " + node.name + "[" + node.arraySize + "];");
            return;
        }
        String s = mapType(node.type) + " " + node.name;
        if (node.value != null) {
            s += " = " + generateExpression(node.value);
        }
        emit(s + ";");
    }

    private void generateReturn(ReturnNode node) {
        if (node.value == null) {
            emit("return;");
        } else {
            emit("return " + generateExpression(node.value) + ";");
        }
    }

    private void generateIf(IfNode node) {
        emit("if(" + generateExpression(node.condition) + ")");
        emit("{"); indent++; generateBlock(node.thenBlock); indent--; emit("}");
        if (node.elseBlock != null) {
            emit("else"); emit("{"); indent++; generateBlock(node.elseBlock); indent--; emit("}");
        }
    }

    private void generateWhile(WhileNode node) {
        emit("while(" + generateExpression(node.condition) + ")");
        emit("{"); indent++; generateBlock(node.body); indent--; emit("}");
    }

    private void generateFor(ForNode node) {
        String init = "";
        if (node.init instanceof VarDeclNode v) {
            init = mapType(v.type) + " " + v.name;
            if (v.value != null) init += "=" + generateExpression(v.value);
        }
        emit("for(" + init + "; " + generateExpression(node.condition)
             + "; " + generateExpression(node.update) + ")");
        emit("{"); indent++; generateBlock(node.body); indent--; emit("}");
    }

    // ====================== ここを修正 ======================
private String generateExpression(ExpressionNode expr) {
    if (expr instanceof NumberNode n) {
        return n.value;
    }
    if (expr instanceof StringNode s) {
        return "\"" + s.value + "\"";
    }
    if (expr instanceof IdentifierNode id) {
        return id.name;
    }
    if (expr instanceof ArrayAccessNode a) {
        return a.name + "[" + generateExpression(a.index) + "]";
    }
    if (expr instanceof BinaryNode b) {
        return "(" + generateExpression(b.left) + " " 
               + b.operator + " " + generateExpression(b.right) + ")";
    }
    if (expr instanceof AssignNode a) {
        String left;
        if (a.index != null) {
            left = a.name + "[" + generateExpression(a.index) + "]";
        } else {
            left = a.name;
        }
        return left + " = " + generateExpression(a.value);
    }
    if (expr instanceof CallNode c) {
        return generateCall(c);
    }
    return "";
}
    private String generateCall(CallNode call) {
        StringBuilder sb = new StringBuilder();
        String name = mapFunction(call.name);
        if (name.startsWith("api.")) name = name.replace(".", "_");
        sb.append(name).append("(");
        for (int i = 0; i < call.args.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(generateExpression(call.args.get(i)));
        }
        sb.append(")");
        return sb.toString();
    }
}