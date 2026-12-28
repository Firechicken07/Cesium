
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
public class Parser {
    private ArrayList<Token> tokens;
    private int position;
    private Logger<ErrorLog> logger;
    
    public Parser(ArrayList<Token> t, Logger<ErrorLog> errLogger){
        tokens = t;
        position = 0;
        logger = errLogger;

    }
    public NodeProg parseProg(){
        boolean errored = false;
        NodeProg programNode = new NodeProg();
        while (peek(0) != null){
            NodeStmt stmtNode = parseStmt();
            if (stmtNode!=null){
                programNode.stmts.add(stmtNode);
            }
            else{
                errored = true;
                //logError("Could not parse statement",ErrorType.CompileTime);
                pop();
                continue;
        
            }
        }
        if(errored || !logger.isEmpty()){
            logger.printErrorLogs();
            return null;
        }
        return programNode;
    }
    private NodeStmt parseStmt(){
            if (popIf(TokenType.leave)){
                if(!popIf(TokenType.openPren)){
                    logError("Expected '('");
                    return null;
                }

                NodeStmtLeave stmtLeave = null;
                NodeExpr exprNode = parseExpr(0);
                if (exprNode!=null){
                    stmtLeave = new NodeStmtLeave(exprNode);
                }
                else{
                    return null;
                }
                if(!popIf(TokenType.closePren)){
                    logError("Expected ')'");
                return null;
                }
                if(!popIf(TokenType.semi)){
                    logError("Expected ';'");
                return null;
                }
                
                return stmtLeave;
            }
            else if (
            peekIf(0,TokenType.let) && 
            peekIf(1, TokenType.ident) &&
            peekIf(2, TokenType.colon)

            ){
                pop();
                Token t = pop();
                pop();
                NodeType typeNode = parseType();
                NodeStmtLet letNode = new NodeStmtLet(t);
                letNode.type = typeNode;
                popIf(TokenType.equal);
            
                NodeExpr expr = parseExpr(0);
                if(expr != null){
                    letNode.exprNode = expr;
                    if(!popIf(TokenType.semi)){
                        logError("Expected ';'");
                        return null;
                    }
                    return letNode;
                }
                else{
                    return null;
                }
                
            }
            else if(
                peekIf(0, TokenType.ident) && 
                (peekIf(1, TokenType.colon) || peekIf(1, TokenType.openBracket))
            ){
                
                if(peekIf(1, TokenType.openBracket)){
                    NodeStmtAssginIndex assginIndexNode = new NodeStmtAssginIndex(peek(0));
                    NodeTerm indexNode = parseTerm();
                    if(indexNode != null){
                        assginIndexNode.indexExpr = indexNode;
                    }
                    else{
                        logError("Expected index for array "+assginIndexNode.ident.value);
                        return null;
                    }
                    popError(TokenType.colon, ":");
                    NodeType typeNode = parseType();
                    if(typeNode != null){
                        assginIndexNode.type = typeNode;
                    }
                    popError(TokenType.equal, "=");

                    NodeExpr exprNode = parseExpr(0);
                    if(exprNode != null){
                        assginIndexNode.expr = exprNode;
                    }
                    else{
                        logError("Invaild Expression");
                        return null;
                    }
                    if(!popIf(TokenType.semi)){
                        logError("Expected ';'");
                        return null;
                    }
                    return assginIndexNode;

                }
                else{
                    NodeStmtAssgin assgin = new NodeStmtAssgin(pop(), null);
                    
                    pop();
                    NodeType typeNode = parseType();
                    popError(TokenType.equal, "=");
                    if(typeNode != null){
                        assgin.type = typeNode;
                    }
                    NodeExpr exprNode = parseExpr(0);
                    if(exprNode != null){
                        assgin.expr = exprNode;
                        
                    }
                    
                    else{
                        logError("Invaild Assigment to var "+assgin.ident.value);
                        return null;
                    }
                    if(!popIf(TokenType.semi) && peekIf(1, TokenType.closePren)){
                        logError("Expected ';'");
                        return null;
                    }
                    return assgin;
                }
            }
            else if(peekIf(0, TokenType.openCurly)){
                NodeScope scopeNode = parseScope();
                if(scopeNode!=null){
                    return scopeNode;
                }
                else{                    
                    return null;
                }
            }
            else if (popIf(TokenType._if)){
                if(!popIf(TokenType.openPren)){
                    logError("Expected '('");
                    return null;
                }
                NodeExpr expr = parseExpr(0);
                NodeStmtIf ifNode = new NodeStmtIf(null, null);
                if(expr!= null){
                    ifNode.expr = expr;
                }
                else{
                    return null;
                }
                if(!popIf(TokenType.closePren)){
                    logError("Expected ')'");
                    return null;
                }
                NodeScope scopeNode = parseScope();
                if(scopeNode != null){
                    ifNode.scope = scopeNode;
                }
                else{
                    return null;
                }
                NodeStmtIfPred predNode = parseIfPred();
                ifNode.ifPred = predNode;
                return ifNode;

            }
            else if (popIf(TokenType._while)){
                
                if(!popIf(TokenType.openPren)){
                    logError("Expected '('");
                    
                }
                NodeExpr exprNode = parseExpr(0);
                NodeStmtWhile whileNode = new NodeStmtWhile(null, null);
                if(exprNode != null){
                    whileNode.expr = exprNode;
                }
                else{
                    logError("Expected Expression");
                }
                if(!popIf(TokenType.closePren)){
                    logError("Expected ')'");
                    
                }
                
                NodeScope scopeNode = parseScope();
                if(exprNode != null){
                    whileNode.scope = scopeNode;
                }
                else{
                    logError("Invaild Scope");
                }
                return whileNode;
            }
            else if(peekIf(0, TokenType._for)){
                pop();
                popError(TokenType.openPren, "(");
                NodeStmtFor forNode = new NodeStmtFor();
                NodeStmt assginNode = parseStmt();
                
                if(assginNode == null){
                    logError("Expected Assign Statement");
                }
                forNode.assginStmt = assginNode;
                NodeExpr conditionNode = parseExpr(0);
                if(conditionNode == null){
                    logError("Expected Conditional Expression");
                }
  
                forNode.conditionExpr = conditionNode;
                popError(TokenType.semi, ";");
    
                NodeStmt counterNode = parseStmt();
                if(counterNode == null){
                    logError("Expected Counter Expression");
                }

                forNode.counterExpr = counterNode;
                popError(TokenType.closePren, ")");
                
                NodeScope scopeNode = parseScope();
                if(scopeNode == null){
                    logError("Expected Scope");
                }
                scopeNode.stmts.addFirst(assginNode);
                scopeNode.stmts.add(1,counterNode);
                forNode.scope = scopeNode;
                return forNode;

            }
            else if(peekIf(0,TokenType.print)){
                String str = peek(0).value;
                NodeStmtPrintf printfNode = new NodeStmtPrintf(pop());
                ArrayDeque<NodeType> argTypes = new ArrayDeque<>();
                for(int charIndex = 0; charIndex < str.length(); charIndex++){
                    char c = str.charAt(charIndex);
                    
                    if(c == '%'){
                        switch (str.charAt(charIndex+1)) {
                            case 'd':
                                argTypes.push(new NodeType("integer"));
                                break;
                            case 'f':
                                argTypes.push(new NodeType("float"));
                                break;
                            case 'c':
                                argTypes.push(new NodeType("character"));
                            case 's':
                                argTypes.push(new NodeType("string"));
                            default:
                                logError("Missing expected argument type for print statement");
                                break;
                        }
                    }
                }
                printfNode.argTypes = argTypes;
                if(!popIf(TokenType.openPren)){
                    logError("Expected '('");
                }
                ArrayList<NodeExpr> exprList = new ArrayList<>();
                NodeExpr expr = parseExpr(0);
                while(expr != null){
                    exprList.add(expr);
                    expr = parseExpr(0);
                }
                printfNode.exprs = exprList;
                if(!popIf(TokenType.closePren)){
                    logError("Expected ')'");
                }
                if(!popIf(TokenType.semi)){
                    logError("Expected ';'");
                }
                return printfNode;
            }
            else if(popIf(TokenType._break)){
                if(!popIf(TokenType.semi)){
                    logError("Expected ';' ");
                }
                return new NodeStmtBreak();
            }
            else if(peekIf(0,TokenType.ident)){
                NodeStmtFuncDeclare funcDec = new NodeStmtFuncDeclare(pop());
                if(popIf(TokenType.openPren)){
                    
                    NodeType rType = new NodeType("void");
                    ArrayList<NodeExprParam> params = new ArrayList<>();
                    NodeExprParam param = null;
                    while (!peekIf(0,TokenType.closePren)) {
                        popIf(TokenType.seperator);
                            param = new NodeExprParam(pop());
                            if(popIf(TokenType.colon)){
                                NodeType typeNode = parseType();
                                param.type = typeNode;
                            }
                            params.add(param);
                    }
                    
                    if(!popIf(TokenType.closePren)){
                        logError("Expected ')'");
                    }
                    if(popIf(TokenType.arrowR)){
                        rType = parseType();
                        if(rType == null){
                            funcDec.returnType = new NodeType("dynamic");
                        }
                        funcDec.returnType = rType;
                    }
                    NodeScope scopeNode = parseScope();
                    
                    if(scopeNode != null){
                        funcDec.funcBody = scopeNode;
                    }
                    else{
                        logError("Expected scope");
                    }
                    
                    funcDec.params = params;
                    return funcDec;
                }
                else{
                    logError("Expected '('");
                }
                
            }
            else if(popIf(TokenType._return)){
                NodeStmtReturn returnNode = new NodeStmtReturn();
                if(!peekIf(0, TokenType.semi)){
                    returnNode.expr = parseExpr(0);
                    popIf(TokenType.semi);
                }
                else{
                    pop();
                    returnNode.returnType = new NodeType("void");
                }
                return returnNode;
            }
            else{
                //logError("Expected '()' for function decleration/calling");
                //logError("Invaild identifier");
            }
            
            
            return null;    
    }
    private NodeType parseType(){
        if(popIf(TokenType._void)){
            return new NodeType("void");

        }
        else if(popIf(TokenType.integerType)){
            if(peekIf(0, TokenType.openBracket)){
                pop();
                popError(TokenType.closeBracket, "]");
                return new NodeType("integer_array");
            }
            return new NodeType("integer");
        }
        else{
            return null;
        }
    }
    private NodeStmtIfPred parseIfPred(){
        if(popIf(TokenType._elif)){
            if(!popIf(TokenType.openPren)){
                logError("Expected '('");
                return null;
            }
            NodeExpr exprNode = parseExpr(0);
            NodeIfPredElif elifNode = new NodeIfPredElif(null, null, null);
            if(exprNode != null ){
                elifNode.expr = exprNode;
            }
            else{
                logError("Expected Expression");
                return null;
            }
            if(!popIf(TokenType.closePren)){
                logError("Expected ')'");
                return null;
            }
            
            
            NodeScope scopeNode = parseScope();
            if(scopeNode != null){
                elifNode.scope = scopeNode;
            }
            else{
                logError("Expected scope after statement");
                return null;
            }
            NodeStmtIfPred predNode = parseIfPred();
            elifNode.ifPred = predNode;
            return elifNode;
        
        }
        if(popIf(TokenType._else)){
            NodeScope scopeNode = parseScope();
            NodeIfPredElse elseNode = new NodeIfPredElse(null);
            if(scopeNode != null){
                elseNode.scope = scopeNode;
            }
            else{
                logError("Expected scope after statement");
                return null;
            }
            return elseNode;
        }
       


        return null;
    }
    
    private NodeScope parseScope(){
        if (popIf(TokenType.openCurly)){
            NodeScope scopeNode = new NodeScope();
            NodeStmt stmtNode = parseStmt();
            while(stmtNode != null){
                scopeNode.stmts.add(stmtNode);
                stmtNode = parseStmt();
            }
            if(!popIf(TokenType.closeCurly)){
                logError("Expected '}'");
                return null;
            }
            
            NodeScope scope = scopeNode;
            return scope;
        }
        else{
            logError("Expected '{'");
            return null;
        }
    }

    private NodeExpr parseExpr(int minPrecedence){
        if(minPrecedence <= -1){
            minPrecedence = -1;
        }
        NodeExpr LExprNode = null;
        NodeExpr termNode = null;
        NodeExpr exprNode = null;

        if(peekIf(0, TokenType.ident) && peekIf(1, TokenType.openPren)){
            LExprNode = parseFuncCall();
        }
        else{
            termNode = parseTerm();
            if(termNode  != null){
                LExprNode = termNode;
            }            
        }
        while (true) {
            Token currentNode = peek(0);
            if(currentNode == null || currentNode.type == TokenType.semi){
                break;
            }
            int binaryPrecedence = currentNode.getPrecedence();
            if(binaryPrecedence == -1 || binaryPrecedence < minPrecedence){
                break;
            }

            Token operator = pop();
            int nextMinPrecedence = binaryPrecedence + 1;
            NodeExpr RExprNode = parseExpr(nextMinPrecedence);
            
            if(RExprNode == null){
                logError("Invaild Expresion");
                return null;
            }
            if(operator.type == TokenType.plus){
                NodeBinaryExprAdd addNode = new NodeBinaryExprAdd(LExprNode, RExprNode);
                exprNode = addNode;
            }
            else if(operator.type == TokenType.hyphen){
                NodeBinaryExprSub subNode = new NodeBinaryExprSub(LExprNode, RExprNode);
                exprNode = subNode; 
            }
            else if(operator.type == TokenType.star){
                NodeBinaryExprMult multNode = new NodeBinaryExprMult(LExprNode, RExprNode);
                exprNode = multNode; 
            }
            else if(operator.type == TokenType.fslash){
                NodeBinaryExprDiv divNode = new NodeBinaryExprDiv(LExprNode, RExprNode);
                exprNode = divNode; 
            }
            else if(operator.type == TokenType.greaterThan){
                NodeConditExprGreater greatNode = new NodeConditExprGreater(LExprNode, RExprNode);
                exprNode = greatNode; 
            }
            else if(operator.type == TokenType.greaterThanEQ){
                NodeConditExprGreaterEQ greaterEQNode = new NodeConditExprGreaterEQ(LExprNode, RExprNode);
                exprNode = greaterEQNode; 
            }
            else if(operator.type == TokenType.lessThan){
                NodeConditExprLess lessNode = new NodeConditExprLess(LExprNode, RExprNode);
                exprNode = lessNode; 
            }
            else if(operator.type == TokenType.lessThanEQ){
                NodeConditExprLessEQ lessEQNode = new NodeConditExprLessEQ(LExprNode, RExprNode);
                exprNode = lessEQNode; 
            }
            else if(operator.type == TokenType.equalEqual){
                NodeConditExprEEQQ EEQQNode = new NodeConditExprEEQQ(LExprNode, RExprNode);
                exprNode = EEQQNode; 
            }
            else if(operator.type == TokenType.notEqual){
                NodeConditExprNotEQ notEQNode = new NodeConditExprNotEQ(LExprNode, RExprNode);
                exprNode = notEQNode; 
            }
            else if(operator.type == TokenType.and){
                NodeConditExprAND andNode = new NodeConditExprAND(LExprNode, RExprNode);
                exprNode = andNode;
            }
            else if(operator.type == TokenType.or){
                NodeConditExprOR orNode = new NodeConditExprOR(LExprNode, RExprNode);
                exprNode = orNode;
            }
            else{
                return null;
            }

            // Arithmetic preserves the operand type; comparisons and logical
            // operators always produce an integer truth value.
            if (exprNode instanceof NodeConditExpr) {
                exprNode.type = new NodeType("integer");
            } else {
                exprNode.type = LExprNode.type != null ? LExprNode.type : RExprNode.type;
            }
            
            LExprNode = exprNode;
            
        }

        return LExprNode;
    }
    private NodeExpr parseFuncCall(){
        NodeExprFuncCall functionCall = new NodeExprFuncCall(pop());
        if (popIf(TokenType.openPren)) {
            ArrayList<NodeExprParam> params = new ArrayList<>();
            NodeExprParam param = null;
            while (!peekIf(0,TokenType.closePren)) {
                    popIf(TokenType.seperator);
                    param = new NodeExprParam(peek(0));
                    NodeExpr exprNode = parseExpr(0);
                    if(exprNode != null){
                        param.expr = exprNode;
                        if (exprNode.type != null) param.type = exprNode.type;
                        params.add(param);
                    }
                    else{
                        logError("Expected expression");
                    }
                }
            functionCall.params = params;
            if (!popIf(TokenType.closePren)) {
                logError("Expected ')'");
                return null;
            }
            return functionCall;
        }
        else{
            logError("Expected '('");
            return null;

        }
        
    }
    private NodeTerm parseTerm(){
        if(peekIf(0, TokenType.integer)){
            NodeTermInteger nodeInt = new NodeTermInteger(pop());
            nodeInt.type = new NodeType("integer_single");
            
            return nodeInt;
        }
        else if(peekIf(0, TokenType.ident) && peekIf(1, TokenType.openBracket)){
            NodeTermBracket bracketNode = new NodeTermBracket(pop());
            if(!popIf(TokenType.openBracket)){
                logError("Expected ']'");
                return null;
            }
            bracketNode.expr = parseExpr(0);
            bracketNode.type = new NodeType("integer_single");
            if(!popIf(TokenType.closeBracket)){
                logError("Expected ']'");
                return null;
            }
            if(peekUntil(TokenType.equal)){
                bracketNode.writing = true;
                bracketNode.reading = false;
            }
            else{
                bracketNode.writing = false;
                bracketNode.reading = true;
            }

            return bracketNode;
        }
        else if(peekIf(0, TokenType.ident)){
            Token name = pop();
            NodeTermIdent nodeIdent = new NodeTermIdent(name);
            return nodeIdent;
        
        }
        else if (peekIf(0, TokenType.openPren)){
                if(!popIf(TokenType.openPren)){
                    logError("Expected '('");
                    return null;
                    }
                NodeExpr exprNode = parseExpr(0);
                if(exprNode == null){
                    return null;
                }
                if(!popIf(TokenType.closePren)){
                    logError("Expected ')'");
                    return null;
                }
                NodeTerm term = new NodeTermParen(exprNode);
                term.type = exprNode.type;
                return term;
            }
        else{
                return null;
            
        }
    }
    private Token peek(int offset){
        if (position+offset >= tokens.size()){
            return null;
        }
        return tokens.get(position+offset);
        
    }
    private Token pop(){
        try {
            return tokens.get(position++);
        } catch (Exception e) {
           return null;
        }
        
    }
    private boolean popIf(TokenType expected){
        if (peekIf(0, expected)){
            pop();
            return true;
        }
        else {
            return false;
        }    
    }
    private boolean peekIf(int offset, TokenType expected){
        if (peek(offset) != null && peek(offset).type == expected ){
            return true;
        }
        else{
            return false;
        }
    }
    private boolean peekAhead(int dis, TokenType expected){
        for(int i = 0; i <= dis; i++){
            if(i > tokens.size()){
                return false;
            }
            if(peekIf(i, expected)){
                return true;
            }
        }
        return false;
    }
    private boolean peekUntil(TokenType expected){
        for(int i = 0; i < tokens.size(); i++){
            if(peekIf(i, TokenType.semi)){
                return false;
            }
            if(peekIf(i, expected)){
                return true;
            }
        }
        return false;
    }
    private boolean peekHasType(int offset){
        if(peekIf(offset, TokenType.integerType)){
            return true;
        }
        return false;
    }
    private void popError(TokenType type, String expected){
        if(!popIf(type)){
            logError("Expected '"+expected+"'");
        }
    }
    private void logError(String errMsg){
        Token failedToken = peek(-1);

        ErrorLog log = new ErrorLog(
        ErrorType.Syntax, 
        failedToken.line, 
        failedToken.col, 
        errMsg,
        failedToken.dataLine
        );

 
        logger.addLog(log);
    }

}
