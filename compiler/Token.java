
enum TokenType{
    openPren, closePren, 
    openCurly, closeCurly, 
    openBracket, closeBracket, 
    dot, colon,
    //Operators/conditionals
    plus, star, hyphen, fslash, equal, greaterThan, greaterThanEQ, lessThan,
    lessThanEQ,equalEqual, notEqual,and,or,
    
    //Keywords
    leave, print, let, semi,
    //
    ident, integer, arrowR, seperator, 

    integerType, charType,

    param, returnType,
    //
    _break, _if, _else, _elif, _while, _void, _return, _for

}
public class Token {
    TokenType type;
    String value;
    String dataLine;
    int line;
    int col;
    public Token(TokenType tokenType, String tokenValue){
        value = tokenValue;
        type = tokenType;

    }
    public Token(TokenType tokenType, int row, int column,String data, String tokenValue){
        value = tokenValue;
        type = tokenType;
        line = row;
        col = column;
        dataLine = data;
    }
    public int getPrecedence() {
    switch(type) {
        case or:
            return 1;

        case and:
            return 2;

        case equalEqual:
        case notEqual:
            return 3;

        case greaterThan:
        case greaterThanEQ:
        case lessThan:
        case lessThanEQ:
            return 4;

        case plus:
        case hyphen:
            return 5;

        case star:
        case fslash:
            return 6;

        default:
            return -1;
    }
}
    @Override
    public String toString(){
        if(value == null){
            return "Token Type: "+type;
        }
        return "Token Type: "+type+" Token Value: "+value+" Position"+line+":"+col;
    }
}
