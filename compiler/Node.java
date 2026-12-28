
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;



public abstract class Node {}
class NodeProg {
    ArrayList<NodeStmt> stmts;
    public NodeProg(){
        stmts = new ArrayList<>();
    }
}
abstract class NodeStmt extends Node{}

class NodeStmtLeave extends NodeStmt {   
    NodeExpr exprNode;
    public NodeStmtLeave(NodeExpr node){
        exprNode = node;
        
    }

    @Override
    public String toString(){
        return exprNode.toString();
    }
}

class NodeStmtLet extends NodeStmt{
    NodeExpr exprNode;
    NodeType type;
    Token ident;
    public NodeStmtLet(Token token){
        ident = token;
    }
}
class NodeStmtIf extends NodeStmt{
    NodeExpr expr;
    NodeScope scope;
    NodeStmtIfPred ifPred;
    public NodeStmtIf(NodeExpr exprNode, NodeScope scopeNode){
        expr = exprNode;
        scope = scopeNode;
    }
}
class NodeStmtWhile extends NodeStmt{
    NodeExpr expr;
    NodeScope scope;
    public NodeStmtWhile(NodeExpr exprNode, NodeScope scopeNode){
        expr = exprNode;
        scope = scopeNode;
    }
}
class NodeStmtFor extends NodeStmt{
    NodeStmt assginStmt;
    NodeExpr conditionExpr;
    NodeStmt counterExpr;
    NodeScope scope;
}
class NodeStmtAssgin extends NodeStmt{
    Token ident;
    NodeType type;
    NodeExpr expr;
    public NodeStmtAssgin(Token t, NodeExpr exprNode){
        ident = t;
        expr = exprNode;
    }
}

class NodeStmtAssginIndex extends NodeStmt{
    Token ident;
    NodeType type;
    NodeExpr indexExpr;
    NodeExpr expr;
    public NodeStmtAssginIndex(Token t){
        ident = t;
    }
}
class NodeStmtPrintf extends NodeStmt{
    ArrayList<NodeExpr> exprs;
    ArrayDeque<NodeType> argTypes;
    Token printStatement;
    public NodeStmtPrintf(Token pfStmt){
        printStatement = pfStmt;
        exprs = new ArrayList<>();
        argTypes = new ArrayDeque<>();
    }
}
class NodeScope extends NodeStmt{
    ArrayList<NodeStmt> stmts;
    public NodeScope(){
        stmts = new ArrayList<>();
    }
}


class NodeStmtFuncDeclare extends NodeStmt{
    Token funcName;
    NodeType returnType;
    NodeScope funcBody;
    ArrayList<NodeExprParam> params;
    public NodeStmtFuncDeclare(Token t){
        funcName = t;
    }
}
class NodeStmtStructCreate extends NodeStmt{
    Token ident;
    ArrayList<NodeStmtAssgin> fields;
    public NodeStmtStructCreate(Token t){
        ident = t;
    }
}
class NodeStmtReturn extends NodeStmt{
    NodeType returnType;
    NodeExpr expr;
    public NodeStmtReturn(){}
}
class NodeStmtBreak extends NodeStmt{
    public NodeStmtBreak(){
        
    }
}
abstract class NodeStmtIfPred extends NodeStmt{}

class NodeIfPredElse extends NodeStmtIfPred{
    NodeScope scope;
    
    public NodeIfPredElse(NodeScope scopeNode){
        scope = scopeNode;
    }
}
class NodeIfPredElif extends NodeStmtIfPred{
    NodeExpr expr;
    NodeScope scope;
    NodeStmtIfPred ifPred;
    public NodeIfPredElif(NodeExpr exprNode, NodeScope scopeNode, NodeStmtIfPred ifPredNode ){
        expr = exprNode;
        scope = scopeNode;
        ifPred = ifPredNode;
    }
}

abstract class NodeExpr extends Node{
    // Resolved/inferred type for this expression.  Keeping it on the common
    // expression base lets every consumer (including nested expressions) use
    // the same binding instead of inspecting individual term subclasses.
    NodeType type;
}
class NodeExprFuncCall extends NodeExpr{
    Token funcName;
    ArrayList<NodeExprParam> params;
    NodeType returnType;
    public NodeExprFuncCall(Token t){
        funcName = t;
    }
}
class NodeExprParam extends NodeExpr{
    NodeExpr expr;
    Token ident;
    NodeType type;
    public NodeExprParam(Token t){
        ident = t;
    }

}
abstract class NodeBinaryExpr extends NodeExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;
}

class NodeBinaryExprAdd extends NodeBinaryExpr{
    //NodeExpr leftExprNode;
    //NodeExpr rightExprNode;

    public NodeBinaryExprAdd(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeBinaryExprSub extends NodeBinaryExpr{
    //NodeExpr leftExprNode;
    //NodeExpr rightExprNode;

    public NodeBinaryExprSub(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeBinaryExprMult extends NodeBinaryExpr{
    //NodeExpr leftExprNode;
    //NodeExpr rightExprNode;

    public NodeBinaryExprMult(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeBinaryExprDiv extends NodeBinaryExpr{
    //NodeExpr leftExprNode;
    //NodeExpr rightExprNode;

    public NodeBinaryExprDiv(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
abstract class NodeConditExpr extends NodeExpr{}
class NodeConditExprGreater extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprGreater(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprGreaterEQ extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprGreaterEQ(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprLess extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprLess(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprLessEQ extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprLessEQ(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprEEQQ extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprEEQQ(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprNotEQ extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprNotEQ(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
    
}
class NodeConditExprAND extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprAND(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
}
class NodeConditExprOR extends NodeConditExpr{
    NodeExpr leftExprNode;
    NodeExpr rightExprNode;

    public NodeConditExprOR(NodeExpr LExprNode, NodeExpr RExprNode){
        leftExprNode = LExprNode;
        rightExprNode = RExprNode;
    }
}

abstract class NodeTerm extends NodeExpr{}
class NodeTermInteger extends NodeTerm{
    Token integer;
    public NodeTermInteger(Token intToken){
        integer = intToken;
    }
}

class NodeTermIdent extends NodeTerm{
    Token ident;
    public NodeTermIdent(Token identToken){
        ident = identToken;
    }
    @Override
    public String toString(){
        return "Value: "+ident.value+" Type: "+ident.type;
    }
}
class NodeTermParen extends NodeTerm{
    NodeExpr expr;
    public NodeTermParen(NodeExpr expressionNode){
        expr  = expressionNode;
    }
    @Override
    public String toString(){
        return expr.toString();
    }
}
class NodeTermBracket extends NodeTerm {
    Token ident;
    NodeExpr expr;
    boolean reading;
    boolean writing;
    public NodeTermBracket(Token t){
        ident = t;
    }

}
class NodeTermFieldAccess extends NodeTerm {
    Token ident;
    Token feild;
    ArrayList<Token> feilds;
    boolean reading;
    boolean writing;
    public NodeTermFieldAccess(Token t){
        ident = t;
    }
}
class NodeType extends Node{
    static HashSet<String> typeSet = new HashSet<>();
    String type;
    public NodeType(String type){
        this.type = type;
        if(!typeSet.contains(type)){
            typeSet.add(type);
        }
        
    }
    static HashSet<String> getTypes(){
        return typeSet;
    }
    static void addType(String type){
        typeSet.add(type);
    }
    public void setType(String type){
        this.type = type;
    }
    public boolean vaild(){
        return typeSet.contains(this.type) && !this.type.equals("void");
    }
    public boolean isType(String type){
        return this.type.equals(type);
    }
    public boolean isTypeOf(String of){
        return this.type.contains(of);
    }
}



