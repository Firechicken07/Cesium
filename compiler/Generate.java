import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;


public class Generate {

    // -------------------------------------------------------------------------
    // Var
    // -------------------------------------------------------------------------
    private class Var {
        final String  name;
        Var(String name) {
            this.name = name;
        }
    }



    private final NodeProg             root;
    private final StringBuilder        output;
    private final StringBuilder        globalVars;
    private       String               nameLabel;

    private int stackPointer;
    private int labelCount;

    private int  scopeDepth  = 0;


    private final ArrayList<Var>                        variables;
    private final Deque<Integer>                        scopes;
    private final Logger<ErrorLog>                      logger;
    private final ArrayList<String>                     definedFunctions;
    private final Map<String, ArrayList<NodeExprParam>> functionMap;
    private final Map<String, Var>                      varMap;

    private static final String C_RESERVED = "leave";
    private boolean isCReserved = false;
    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    public Generate(NodeProg rootNode, Logger<ErrorLog> errLogger) {
        nameLabel        = "Label";
        root             = rootNode;
        logger           = errLogger;
        stackPointer     = 8;
        labelCount       = 0;
        variables        = new ArrayList<>();
        scopes           = new ArrayDeque<>();
        definedFunctions = new ArrayList<>();
        globalVars       = new StringBuilder();
        output           = new StringBuilder();
        functionMap      = new HashMap<>();
        varMap           = new HashMap<>();
        findDefinedFunctions();
    }

    public String generateProgram() {
        output.append("#include <stdlib.h>\n");
        output.append("#include <stdio.h>\n");
        output.append("#include \"../runtime/value.h\"\n");

        for (NodeStmt stmt : root.stmts) {
            if (stmt == null) continue;
            generateStatement(stmt);
        }

        if (definedFunctions.isEmpty()) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "No declared functions; \"main\" is required to compile the program"));
        } else if (!definedFunctions.get(0).equals("main")) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "\"main\" was not the first declared function; \"main\" is required"));
        }

        if (!logger.isEmpty()) {
            logger.printErrorLogs();
        }

        //output.insert(13, globalVars.toString() + "\n");
        return output.toString();
    }

    // =========================================================================
    // Statements
    // =========================================================================
    private void generateFunctionDeclare(NodeStmtFuncDeclare node){
        if(node.funcName.value.equals("main")){
            output.append("int ");
        }
        output.append(node.funcName.value);
        output.append("(");
        for(int index = 0; index < node.params.size(); index++){
            NodeExprParam paramNode = node.params.get(index);
            generateExpression(paramNode);
            if(index != node.params.size()-1){
                output.append(",");
            }
        }
        output.append(")");
        generateScope(node.funcBody);
        return;


    }
    public void generateStatement(NodeStmt stmt) {

        if (stmt instanceof NodeStmtReturn returnNode) {
            output.append("return");
            if (returnNode.expr != null) 
                generateExpression(returnNode.expr);
            output.append(";\n");
            return;
        }

        //TODO
        if (stmt instanceof NodeStmtFuncDeclare funcNode) {
            generateFunctionDeclare(funcNode);
            return;
        }

        //TODO
        if (stmt instanceof NodeStmtPrintf printfNode) {
            isCReserved = true;
            output.append("printf(");
            output.append(printfNode.printStatement.value);
            if(!printfNode.exprs.isEmpty()){
                output.append(",");
            }
            for(int exprIndex = 0; exprIndex < printfNode.exprs.size(); exprIndex++){
                generateExpression(printfNode.exprs.get(exprIndex));
                if(exprIndex != printfNode.exprs.size()-1){
                    output.append(",");
                }
            }
             output.append(");\n");
            isCReserved = false;
            return;
        }


        if (stmt instanceof NodeStmtLeave leaveNode) {
            isCReserved = true;
            output.append("exit(");
            generateExpression(leaveNode.exprNode);
            output.append(");\n");
            isCReserved = false;
            return;
        }

        if (stmt instanceof NodeStmtLet letNode) {
            String varName = letNode.ident.value;
            if (varMap.containsKey(varName)) {
                Token t = letNode.ident;
                logger.addLog(new ErrorLog(ErrorType.Syntax,
                    t.line, t.col,
                    "Variable " + t.value + " has already been assigned",
                    t.dataLine));
                return;
            }


            if (letNode.type.isTypeOf("array")) {
                
                Var v = new Var(varName);
                variables.add(v);
                varMap.put(varName, v);
                output.append("Value "+varName+"[");
                generateExpression(letNode.exprNode);
                output.append("]");
                output.append(";\n");

            } else {
                Var v = new Var(varName);
                variables.add(v);
                varMap.put(varName, v);

                if(letNode.exprNode instanceof NodeTerm){
                    output.append("Value "+varName+" = value_"+letNode.type.type+"(");
                    generateExpression(letNode.exprNode);
                    output.append(");\n");
                }
                else{
                    output.append("Value "+varName+" = ");
                    generateExpression(letNode.exprNode);
                    output.append(";\n");
                }
                
            }

            
            return;
        }
        if (stmt instanceof NodeStmtAssgin assignNode) {
            String ident = assignNode.ident.value;
            Var v = varMap.get(ident);
            if(!ident.contains("[")){
                if (v == null) {
                    Token t = assignNode.ident;
                    logger.addLog(new ErrorLog(ErrorType.Syntax,
                        t.line, t.col,
                        "Variable " + t.value + " has not been assigned",
                        t.dataLine));
                    return;
                }
            }
            output.append("Value "+ident+" = ");
            generateExpression(assignNode.expr);
            output.append(";\n");
            return;
        }

        // -- assign array element --------------------------------------------
        //TODO
        if (stmt instanceof NodeStmtAssginIndex assignIndexNode) {
            output.append(assignIndexNode.ident.value+"[");
            generateExpression(assignIndexNode.indexExpr);
            output.append(" = ");          // rcx = index
            generateExpression(assignIndexNode.expr);
            output.append(";\n");
            return;
        }

        // -- if --------------------------------------------------------------
        //TODO
        if (stmt instanceof NodeStmtIf ifNode) {
            String endLabel  = genLabel();
            String elseLabel = genLabel();

            if (ifNode.expr instanceof NodeTermIdent identNode) {
                generateTerm(identNode);
                pop("rax");
                output.append("     test rax, rax\n");
                output.append("     jz ").append(elseLabel).append("\n");
                generateScope(ifNode.scope);
                output.append(elseLabel).append(":\n");
            } else if (ifNode.expr instanceof NodeConditExprAND andNode) {
                generateExpression(andNode);
                generateScope(ifNode.scope);
                output.append("     jmp ").append(endLabel).append("\n");
                output.append(elseLabel).append(":\n");
            } else if (ifNode.expr instanceof NodeConditExprOR) {
                generateExpression(ifNode.expr);
                pop("rbx");
                pop("rax");
                output.append("     or rax, rbx\n");
                output.append("     cmp rax, 0\n");
                output.append("     jz ").append(elseLabel).append("\n");
                generateScope(ifNode.scope);
                output.append("     jmp ").append(endLabel).append("\n");
                output.append(elseLabel).append(":\n");
            } else {
                generateExpression(ifNode.expr);
                pop("rax");
                output.append("     test rax, rax\n");
                output.append("     jz ").append(elseLabel).append("\n");
                generateScope(ifNode.scope);
                output.append("     jmp ").append(endLabel).append("\n");
                output.append(elseLabel).append(":\n");
            }

            if (ifNode.ifPred != null) generateIfPred(ifNode.ifPred);
            output.append(endLabel).append(":\n");
            return;
        }

        // -- while -----------------------------------------------------------
        //TODO
        if (stmt instanceof NodeStmtWhile whileNode) {
            String startLabel = genLabel();
            String endLabel   = genLabel();
            output.append(startLabel).append(":\n");
            generateExpression(whileNode.expr);
            pop("rax");
            output.append("     test rax, rax\n");
            output.append("     jz ").append(endLabel).append("\n");
            generateScope(whileNode.scope);
            output.append("     jmp ").append(startLabel).append("\n");
            output.append(endLabel).append(":\n");
            return;
        }
        //TODO
        if(stmt instanceof NodeStmtFor forNode){
            String startLabel = genLabel();
            String endLabel   = genLabel();
            beginScope();
            generateStatement(forNode.assginStmt);
            output.append(startLabel).append(":\n");
            generateExpression(forNode.conditionExpr);
            pop("rax");
            output.append("     test rax, rax\n");
            output.append("     jz ").append(endLabel).append("\n");
            generateStatement(forNode.counterExpr);
            for(int i = 0; i< forNode.scope.stmts.size(); i++){
                if(i < 2){
                    continue;
                }
                NodeStmt nodeStmt  = forNode.scope.stmts.get(i);
                generateStatement(nodeStmt);
            }
            endScope();
            output.append("     jmp ").append(startLabel).append("\n");
            output.append(endLabel).append(":\n");
            return;
        }

        // -- break -----------------------------------------------------------
        if (stmt instanceof NodeStmtBreak) {
            output.append("     jmp ").append(getLabel()).append("\n");
            return;
        }

        logger.addLog(new ErrorLog(ErrorType.CompileTime,
            "Statement node not implemented: " + stmt.getClass().getSimpleName()));
    }

    // =========================================================================
    // If predicate
    // =========================================================================
    //TODO
    public void generateIfPred(NodeStmtIfPred ifPred) {
        if (ifPred instanceof NodeIfPredElif elifNode) {
            String elseLabel = genLabel();
            String endLabel  = genLabel();
            generateExpression(elifNode.expr);
            pop("rax");
            output.append("     test rax, rax\n");
            output.append("     jz ").append(elseLabel).append("\n");
            generateScope(elifNode.scope);
            output.append("     jmp ").append(endLabel).append("\n");
            output.append(elseLabel).append(":\n");
            if (elifNode.ifPred != null) generateIfPred(elifNode.ifPred);
            output.append(endLabel).append(":\n");
            return;
        }
        if (ifPred instanceof NodeIfPredElse elseNode) {
            String end = genLabel();
            generateScope(elseNode.scope);
            output.append(end).append(":\n");
        }
    }

    // =========================================================================
    // Scope
    // =========================================================================
    public void generateScope(NodeScope scope) {
        if (scope == null) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "Could not compile scope: scope is null"));
            return;
        }
        beginScope();
        for (NodeStmt stmtNode : scope.stmts) {
            generateStatement(stmtNode);
        }
        endScope();
    }

    // =========================================================================
    // Terms
    // =========================================================================
    public void generateTerm(NodeTerm term) {
        if (term == null) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "Could not compile terminal: terminal is null"));
            return;
        }
            
            if (term instanceof NodeTermIdent identNode) {
                Var v = varMap.get(identNode.ident.value);
                if (v == null) {
                    Token t = identNode.ident;
                    logger.addLog(new ErrorLog(ErrorType.Syntax,
                        t.line, t.col,
                        "Variable " + t.value + " has not been assigned",
                        t.dataLine));
                    return;
                }
            
            if(isCReserved){
                output.append("value_as_"+identNode.type.type+"("+identNode.ident.value+")");
            }
            else{
                output.append(identNode.ident.value);
            }
            return;
        }

        if (term instanceof NodeTermInteger integerNode) {
            try {
                Integer.decode(integerNode.integer.value);
            } catch (NumberFormatException e) {
                Token t = integerNode.integer;
                logger.addLog(new ErrorLog(ErrorType.Syntax,
                    t.line, t.col,
                    "\"" + t.value + "\" is not a valid integer literal",
                    t.dataLine));
                return;
            }
            output.append(integerNode.integer.value);
            return;
        }

        if (term instanceof NodeTermParen parenNode) {
            generateExpression(parenNode.expr);
            return;
        }
        //TODO:
        if (term instanceof NodeTermBracket bracketNode) {

            //arr[1] = 2;
            if(bracketNode.writing){
                output.append(bracketNode.ident.value+"[");
                generateExpression(bracketNode.expr);
                output.append("]");  // index → top of stack
                return;
            }
            //x = arr[1] + 2;
            else if(bracketNode.reading){
                output.append(bracketNode.ident.value+"[");
                generateExpression(bracketNode.expr);
                output.append("]");
                return;
            }
        }

        logger.addLog(new ErrorLog(ErrorType.CompileTime,
            "Terminal node not implemented: " + term.getClass().getSimpleName()));
    }

    // =========================================================================
    // Expressions
    // =========================================================================
    public void generateExpression(NodeExpr expr) {
        if (expr == null) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "Could not compile expression: expression is null"));
            return;
        }

        if (expr instanceof NodeTerm termNode) {
            
            generateTerm(termNode);
        } else if (expr instanceof NodeExprParam paramNode) {
            generateExpression(paramNode.expr);
        } else if (expr instanceof NodeBinaryExprAdd n) {
            output.append("value_add(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
        } else if (expr instanceof NodeBinaryExprSub n) {
            output.append("value_sub(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
        } else if (expr instanceof NodeBinaryExprMult n) {
            output.append("value_mult(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            ;
        } else if (expr instanceof NodeBinaryExprDiv n) {
            output.append("value_div(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
            
        } else if (expr instanceof NodeConditExprGreater n) {
            output.append("value_gt(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprGreaterEQ n) {
            output.append("value_gte(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprLess n) {
            output.append("value_lt(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprLessEQ n) {
            output.append("value_lte(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprEEQQ n) {
            output.append("value_eq(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprNotEQ n) {
            output.append("value_neq(");
            generateExpression(n.leftExprNode);
            output.append(", ");
            generateExpression(n.rightExprNode);
            output.append(")");
            
        } else if (expr instanceof NodeConditExprAND n) {
            generateExpression(n.leftExprNode);
            output.append(" && ");
            generateExpression(n.rightExprNode);

        } else if (expr instanceof NodeConditExprOR n) {
            generateExpression(n.leftExprNode);
            output.append(" || ");
            generateExpression(n.rightExprNode);
        } else if (expr instanceof NodeExprFuncCall funcNode) {
            String fName = funcNode.funcName.value;
            if (!functionMap.containsKey(fName)) {
                logger.addLog(new ErrorLog(ErrorType.CompileTime,
                    "\"" + fName + "\" is not a defined function"));
                return;
            }
            output.append(fName+"(");
            for (NodeExpr param : funcNode.params) {
                generateExpression(param);
                output.append(",");
            }
            output.append(")");
        } else {
            logger.addLog(new ErrorLog(ErrorType.CompileTime,
                "Expression node not implemented: " + expr.getClass().getSimpleName()));
        }
    }


    private void push(String reg) {
        stackPointer += 8;
        output.append("     push ").append(reg).append("\n");
        if (stackPointer < 0) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime, "Stack underflow exception"));
        }
    }

    private void pop(String reg) {
        stackPointer -= 8;
        output.append("     pop ").append(reg).append("\n");
        if (stackPointer < 0) {
            logger.addLog(new ErrorLog(ErrorType.CompileTime, "Stack underflow exception"));
        }
    }


    private void popStack(int amount) {
        if (amount <= 0) return;
        output.append("     add rsp, ").append(amount).append("\n");
        stackPointer -= amount;
    }

    // =========================================================================
    // Scope management
    // =========================================================================
    private void beginScope() {
        scopeDepth++;
        scopes.addLast(variables.size());
        output.append("{\n");
    }

    private void endScope() {
        int varsAdded = variables.size() - scopes.getLast();
        if (varsAdded > 0) {
            for (int i = variables.size() - varsAdded; i < variables.size(); i++) {
                varMap.remove(variables.get(i).name);
            }
            // No `add rsp` needed here — the prologue reserved all scalar space
            // up front, and `mov rsp, rbp` in the epilogue reclaims everything.
            variables.subList(variables.size() - varsAdded, variables.size()).clear();
        }
        scopes.removeLast();
        scopeDepth--;
        output.append("}\n");
    }

    // =========================================================================
    // Label helpers
    // =========================================================================
    private String genLabel() {
        return "Label" + (++labelCount);
    }

    private String getLabel() {
        return nameLabel + labelCount;
    }

    // =========================================================================
    // Pre-pass utilities
    // =========================================================================
    private void findDefinedFunctions() {
        Queue<NodeStmt> stmts = new LinkedList<>(root.stmts);
        while (!stmts.isEmpty()) {
            NodeStmt qStmt = stmts.remove();
            if (qStmt instanceof NodeStmtFuncDeclare fn) {
                definedFunctions.add(fn.funcName.value);
                functionMap.put(fn.funcName.value, fn.params);
                stmts.addAll(fn.funcBody.stmts);
            } else if (qStmt instanceof NodeStmtWhile wn) {
                stmts.addAll(wn.scope.stmts);
            } else if (qStmt instanceof NodeStmtIf in) {
                stmts.addAll(in.scope.stmts);
            }
            else if (qStmt instanceof NodeStmtFor fr)  stmts.addAll(fr.scope.stmts);
        }
    }
}
