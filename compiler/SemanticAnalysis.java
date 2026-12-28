import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class SemanticAnalysis {
    private NodeProg programNode;
    //varible tracker
    private Deque<Map<String, NodeType>> scopes;
    private Map<String,NodeStmtFuncDeclare> functions;
    private Map<String,NodeType> funcReturnTypes;
    private Logger<ErrorLog> logger;

    public SemanticAnalysis(NodeProg n, Logger<ErrorLog> errlogger){
        programNode = n;
        logger = errlogger;
        functions = new HashMap<>();
        funcReturnTypes = new HashMap<>();
        scopes = new ArrayDeque<>();
    }
    public void analyzeProgram(){
        for(NodeStmt stmt : programNode.stmts){
            if(stmt instanceof NodeStmtFuncDeclare node){
                functions.put(node.funcName.value, node);
            }
        }
        for(NodeStmt stmt : programNode.stmts){
            analyzeStatement(stmt);
        }
    }
    private void analyzeStatement(NodeStmt stmt){
        if(stmt instanceof NodeStmtFuncDeclare funcDeclare){
            enterScope();
            for(NodeStmt nodeStmt : funcDeclare.funcBody.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeStmtIf ifNode){
            enterScope();
            for(NodeStmt nodeStmt : ifNode.scope.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeStmtWhile whileNode){
            enterScope();
            for(NodeStmt nodeStmt : whileNode.scope.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeIfPredElse elseNode){
            enterScope();
            for(NodeStmt nodeStmt : elseNode.scope.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeIfPredElif elifNode){
            enterScope();
            for(NodeStmt nodeStmt : elifNode.scope.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeStmtFor forNode){
            enterScope();
            for(NodeStmt nodeStmt : forNode.scope.stmts){
                analyzeStatement(nodeStmt);
            }
            exitScope();
        }
        else if(stmt instanceof NodeStmtLet letNode){
            analyzeLet(letNode);
        }
        else if(stmt instanceof NodeStmtLeave leaveNode){
            analyzeLeave(leaveNode);
        }
        else if(stmt instanceof NodeStmtPrintf printfNode){
            
            for(NodeExpr nodeExpr : printfNode.exprs){
                NodeType type = nodeExpr.type;
                NodeType argType = printfNode.argTypes.pop();
                if(type != null){
                    NodeType expressionType = inferType(nodeExpr);
                    if(!isCompatible(type, expressionType)){
                        //error
                        return;
                    }
                    if(!isCompatible(argType, type)){
                        //error
                        return;
                    }
                    type = argType;
                }
                else{
                    type = inferType(nodeExpr);
                }
                
                nodeExpr.type = type;
            }
        }
    }
    private void analyzeLet(NodeStmtLet letNode){
        NodeType type;
        if(letNode.type != null){
            type = letNode.type;

            NodeType expressionType = inferType(letNode.exprNode);
            if(!isCompatible(type, expressionType)){
                //error
                return;
            }
        }
        else{
            type = inferType(letNode.exprNode);
        }
        scopes.peek().put(letNode.ident.value, type);
        letNode.type = type;

    }
    private void analyzeLeave(NodeStmtLeave leaveNode){
        NodeType type = inferType(leaveNode.exprNode);
        if(!type.isType("integer")){
            logger.addLog(new ErrorLog(ErrorType.Logical,"Resulting Expression is not an integer"));
            return;
        }
    }
    private NodeType inferType(NodeExpr node){
        if(node == null){
            return null;
        }
        if(node instanceof NodeBinaryExpr binNode){
            NodeType left = inferType(binNode.leftExprNode);
            NodeType right = inferType(binNode.rightExprNode);
            if(binNode instanceof NodeBinaryExprDiv
            || binNode instanceof NodeBinaryExprMult
            || binNode instanceof NodeBinaryExprAdd
            || binNode instanceof NodeBinaryExprSub){
                return inferArithmeticType(left,right);
            }
            else{
                return null;
            }

        }
        if(node instanceof NodeConditExpr){
            return new NodeType("boolean");
        }
        if(node instanceof NodeTerm termNode){
            return inferTermType(termNode);
        }
        
        return null;

    }
    private NodeType inferArithmeticType(NodeType left, NodeType right){
        if(left.isType(right.type)){
            return left;
        }
        if(left.isType("interger") && right.isType("interger")){
            return left;
        }
        if(left.isType("dynamic") || right.isType("dynamic")){
            return new NodeType("dynamic");
        }
        /*
        if(left.isType("double") || right.isType("double")){
            return new NodeType("double");
        }
        if(left.isType("float") || right.isType("float")){
            return new NodeType("float");
        }
        */
        //error
        return null;
    }
    private NodeType inferTermType(NodeTerm node){
        if(node instanceof NodeTermInteger){
            return new NodeType("integer");
        }
        if(node instanceof NodeTermIdent identNode){
            NodeType type = lookupVarible(identNode.ident.value);
            if(type == null){
                logger.addLog(new ErrorLog(ErrorType.Syntax,"Missing Type for Varible"+identNode.ident.value));
            }
            
            identNode.type = type;
            
            return type;
        }
        logger.addLog(new ErrorLog(ErrorType.Syntax));
        return null;

    }
    private boolean isCompatible(NodeType expected , NodeType actual){
        return expected == actual;
    }
    private void enterScope(){
        scopes.push(new HashMap<>());
    }
    private void exitScope(){
        scopes.pop();
    }
    private NodeType lookupVarible(String name){
        
        for(Map<String, NodeType> scope : scopes){
            if(scope.containsKey(name)){
                return scope.get(name);
            }
        }
        return null;
    }

}
