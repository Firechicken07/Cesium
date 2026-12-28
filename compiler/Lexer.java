import java.util.ArrayList;

public class Lexer {
    // Could we hashmap somehow, to like hash the peeked token instanlty?
    private String data;
    private String[] dataLines;

    private int position;
    private int currentLine;
    private int currentCol;

    private Logger<ErrorLog> logger;
    private ArrayList<Token> tokens;

    public Lexer(String line) {
        data = line;
        position = 0;
        currentLine = 0;
        currentCol = 1;
    }

    public Lexer(String fileStr, Logger<ErrorLog> errLogger) {
        data = fileStr;
        position = 0;
        currentLine = 1;
        currentCol = 1;
        logger = errLogger;
        dataLines = splitLines();
        tokens = new ArrayList<>();

    }

    public String[] splitLines() {
        return data.split("\n");
    }

    public ArrayList<Token> lex() {

        StringBuilder buffer = new StringBuilder();
        while (Character.isDefined(peek(0)) || peek(0) != '\0') {
            if (Character.isAlphabetic(peek(0))) {

                buffer.append(pop());
                while (Character.isDefined(peek(0)) && Character.isAlphabetic(peek(0)) || Character.isDigit(peek(0))) {
                    buffer.append(pop());
                }
                String bufStr = buffer.toString();
                if (bufStr.equals("leave")) {
                    createToken(TokenType.leave, null);
                } else if (buffer.toString().equals("let")) {
                    createToken(TokenType.let, null);
                } else if (bufStr.equals("if")) {
                    createToken(TokenType._if, null);
                } else if (bufStr.equals("elif")) {
                    createToken(TokenType._elif, null);
                } else if (bufStr.equals("else")) {
                    createToken(TokenType._else, null);
                } else if (bufStr.equals("for")) {
                    createToken(TokenType._for, null);
                } else if (bufStr.equals("while")) {
                    createToken(TokenType._while, null);
                } else if (bufStr.equals("break")) {
                    createToken(TokenType._break, null);
                } else if (bufStr.equals("void")) {
                    createToken(TokenType._void, null);
                } else if (bufStr.equals("return")) {
                    createToken(TokenType._return, null);
                } else if (bufStr.equals("int")) {
                    createToken(TokenType.integerType, null);
                } else if (bufStr.equals("print")) {
                    StringBuilder printfStmt = new StringBuilder();
                    if (!popIf('(')) {
                        logError("Expected '(' ");
                    }
                    if (!popIf('\"')) {
                        logError("Expected '\"' ");
                    } else {
                        printfStmt.append("\"");
                    }

                    while (!peekIf(0, '"')) {
                        printfStmt.append(pop());
                    }

                    printfStmt.append(pop());
                    StringBuilder argsStr = new StringBuilder();
                    ArrayList<Token> ts = new ArrayList<>();
                    while (true) {
                        if (peekIf(0, ')')) {
                            break;
                        } else {
                            if (Character.isAlphabetic(peek(0)) ||
                                    Character.isDigit(peek(0)) ||
                                    isSpecialCase(peek(0)) ||
                                    peekIf(0, ',')) {
                                argsStr.append(pop());
                            } else {
                                pop();
                            }
                        }
                    }
                    String[] args = argsStr.toString().split(",");

                    for (String arg : args) {
                        if (arg.trim().isEmpty()) {
                            continue;
                        }
                        try {
                            Integer.decode(arg);
                            ts.add(new Token(TokenType.integer, currentLine, currentCol, dataLines[currentLine - 1],
                                    arg));

                        } catch (Exception e) {

                            if (arg.contains("[")) {
                                String ident = arg.substring(0, arg.indexOf("["));
                                ts.add(new Token(TokenType.ident, currentLine, currentCol, dataLines[currentLine - 1],
                                        ident));
                                String newArg = arg.substring(arg.indexOf("[") + 1, arg.indexOf("]"));
                                ts.add(new Token(TokenType.openBracket, currentLine, currentCol,
                                        dataLines[currentLine - 1], null));
                                try {
                                    Integer.decode(newArg);
                                    ts.add(new Token(TokenType.integer, currentLine, currentCol,
                                            dataLines[currentLine - 1], newArg));
                                } catch (Exception _) {
                                    ts.add(new Token(TokenType.ident, currentLine, currentCol,
                                            dataLines[currentLine - 1], newArg));
                                }
                                ts.add(new Token(TokenType.closeBracket, currentLine, currentCol,
                                        dataLines[currentLine - 1], null));
                            } else {
                                ts.add(new Token(TokenType.ident, currentLine, currentCol, dataLines[currentLine - 1],
                                        arg));
                            }
                        }

                    }
                    String asmFormat = stringToAsmFormat(printfStmt.toString());

                    tokens.add(
                            new Token(TokenType.print, currentLine, currentCol, dataLines[currentLine - 1], asmFormat));
                    if (!popIf(')')) {
                        logError("Expected ')' ");
                    } else {
                        tokens.add(new Token(TokenType.openPren, currentLine, currentCol, dataLines[currentLine - 1],
                                null));
                        for (Token t : ts) {
                            tokens.add(t);
                        }
                        tokens.add(new Token(TokenType.closePren, currentLine, currentCol, dataLines[currentLine - 1],
                                null));
                    }

                } else {
                    createToken(TokenType.ident, buffer.toString());
                }
                buffer = buffer.delete(0, buffer.length());
            } else if (Character.isDigit(peek(0))) {
                while (Character.isDefined(peek(0)) && Character.isDigit(peek(0))) {
                    buffer.append(pop());
                }
                createToken(TokenType.integer, buffer.toString());
                buffer = buffer.delete(0, buffer.length());
            } else if (peek(0) == '/' && peek(1) == '/') {
                pop();
                pop();
                while (peek(0) != '\n' && peek(0) != '\r') {
                    pop();
                }

            } else if (peek(0) == '/' && peek(1) == '*') {
                pop();
                pop();
                while (peek(0) != '*' && peek(1) != '/') {
                    if (peek(0) == '\n') {
                        currentLine++;
                    }
                    pop();
                }
                popIf('*');
                popIf('/');
                if (peek(0) == '\0') {
                    break;
                }
            } else if (peek(0) == '\n') {
                pop();
                currentLine++;
                currentCol = 1;
            } else if (Character.isWhitespace(peek(0))) {
                pop();
                continue;
            } else if (peek(0) == '\0') {
                break;
            }

            else if (peek(0) == ';') {
                createToken(TokenType.semi, null);
                pop();
            } else if (peek(0) == '=' && peekIf(1, '=')) {
                createToken(TokenType.equalEqual, null);
                pop();
                pop();
            } else if (peek(0) == '!' && peekIf(1, '=')) {
                createToken(TokenType.notEqual, null);
                pop();
                pop();
            } else if (peekIf(0, '-') && peekIf(1, '>')) {
                createToken(TokenType.arrowR, null);
                pop();
                pop();
            } else if (peek(0) == '>' && peekIf(1, '=')) {
                createToken(TokenType.greaterThanEQ, null);
                pop();
                pop();
            } else if (peek(0) == '<' && peekIf(1, '=')) {
                createToken(TokenType.lessThanEQ, null);
                pop();
                pop();
            } else if (peek(0) == '&' && peekIf(1, '&')) {
                createToken(TokenType.and, null);
                pop();
                pop();
            } else if (peek(0) == '|' && peekIf(1, '|')) {
                createToken(TokenType.or, null);
                pop();
                pop();
            } else if (peek(0) == ':') {
                createToken(TokenType.colon, null);
                pop();
            } else if (peek(0) == '=') {
                createToken(TokenType.equal, null);
                pop();
            } else if (peek(0) == '(') {
                createToken(TokenType.openPren, null);
                pop();
            } else if (peek(0) == ')') {
                createToken(TokenType.closePren, null);
                pop();
            } else if (peek(0) == '+') {
                createToken(TokenType.plus, null);
                pop();
            } else if (peek(0) == '*') {
                createToken(TokenType.star, null);
                pop();
            } else if (peek(0) == '-') {
                createToken(TokenType.hyphen, null);
                pop();
            } else if (peek(0) == '/') {
                createToken(TokenType.fslash, null);
                pop();
            } else if (peek(0) == '{') {
                createToken(TokenType.openCurly, null);
                pop();
            } else if (peek(0) == '}') {
                createToken(TokenType.closeCurly, null);
                pop();
            } else if (peek(0) == '[') {
                createToken(TokenType.openBracket, null);
                pop();
            } else if (peek(0) == ']') {
                createToken(TokenType.closeBracket, null);
                pop();
            } else if (peek(0) == '>') {
                createToken(TokenType.greaterThan, null);
                pop();
            } else if (peek(0) == '<') {
                createToken(TokenType.lessThan, null);
                pop();
            } else if (peek(0) == ',') {
                createToken(TokenType.seperator, null);
                pop();
            } else if (peek(0) == '.') {
                createToken(TokenType.dot, null);
                pop();
            } else if (peek(0) == '\0') {
                break;
            } else if (peek(0) == '\n') {
                pop();
                currentLine++;
                currentCol = 1;
            } else if (Character.isWhitespace(peek(0))) {
                pop();
                continue;
            } else {
                logError("Invaild Token " + peek(0));
                pop();
                continue;
            }
        }
        if (logger.isEmpty()) {
            return tokens;
        } else {
            logger.printErrorLogs();
            return new ArrayList<Token>();
        }
    }

    private char peek(int offset) {
        if (position + offset > data.length() - 1) {
            return '\0';
        } else {
            return data.charAt(position + offset);
        }
    }

    private boolean peekIf(int offset, char expected) {
        if (peek(offset) != '\0' && peek(offset) == expected) {
            return true;
        }
        return false;
    }

    private char pop() {
        if (position >= data.length()) {
            return '\0';
        }
        currentCol++;
        return data.charAt(position++);
    }

    // pops the current token if it matches the expected char
    private boolean popIf(char expected) {
        if (peekIf(0, expected)) {
            pop();
            return true;
        }
        return false;
    }

    private void logError(String errMsg) {
        ErrorLog log = new ErrorLog(
                ErrorType.Syntax,
                currentLine,
                currentCol,
                errMsg,
                splitLines()[currentLine - 1]);
        logger.addLog(log);
    }

    private String stringToAsmFormat(String str) {
        StringBuilder asmString = new StringBuilder();
        // What happens if there are quotes within quotes?

        int lastIndexStr = str.lastIndexOf("\"");
        String stringLine = str.substring(0, lastIndexStr + 1);
        StringBuilder newLines = new StringBuilder();

        char[] chars = stringLine.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = stringLine.charAt(i);
            /*
             * if((c == '\\' || c=='%') && (stringLine.charAt(i+1) != '\0' &&
             * stringLine.charAt(i+1) == 'n')){
             * newLines.append(", 10");
             * i++;
             * continue;
             * }
             */
            asmString.append(c);

        }
        if (!newLines.isEmpty()) {
            asmString.append(newLines.toString());
        }

        return asmString.toString();
    }

    private void createToken(TokenType type, String data) {
        tokens.add(new Token(type, currentLine, currentCol, dataLines[currentLine - 1], data));
    }

    private boolean isSpecialCase(char c) {
        return (c == '[' || c == ']' || c == '(' || c == ')');
    }

}
