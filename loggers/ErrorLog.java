
public class ErrorLog extends Log{
    private int row;
    private int col;
    private String errorMsg;
    private String dataLine;
    private ErrorType type;
    public ErrorLog(){
        row = -1;
        col = -1;
        errorMsg = null;
        type = null;
        dataLine = null;
    }
    public ErrorLog(ErrorType errType){
        row = -1;
        col = -1;
        errorMsg = null;
        dataLine = null;
        type = errType;
    }
    public ErrorLog(ErrorType errType,String errMsg){
        row = -1;
        col = -1;
        dataLine = null;
        errorMsg = errMsg;
        type = errType;
    }
    public ErrorLog(int errRow, int errCol, String errMsg){
        row = errRow;
        col = errCol;
        errorMsg = errMsg;
        dataLine = null;
        type = null;
    }
    public ErrorLog(ErrorType errType,int errRow, int errCol, String errMsg,String data){
        type = errType;
        row = errRow;
        col = errCol;
        errorMsg = errMsg;
        dataLine = data;
    }
    public void logMsg(boolean tell,String errMsg){
        if(errorMsg == null || errorMsg.isEmpty()){
            if(tell){
                System.out.println("Error message logged");
            }
            errorMsg = errMsg;
        }
        else{
            System.err.println("Error message already logged");
            return;
        }
    }
    public void logIndex(boolean tell, int errRow, int errCol){
        if(row == -1 && col == -1){
            if(tell){
                System.out.println("Error index logged");
            }
            row = errRow;
            col = errCol;
        }
        else{
            System.err.println("Error Index already logged");
            return;
        }
    } 
    public void log(boolean tell,String errMsg, int errRow, int errCol){
        logMsg(tell, errMsg);
        logIndex(tell, errRow, errCol);
    }
    @Override
    public String toString(){
        
        if(type != null && errorMsg != null && (col == -1 || row == -1)){
            return String.format("%s Error has occured: %s",type.toString(),errorMsg);
        }
        if(type == null || errorMsg == null || col == -1 || row == -1){
            return "Nothing logged";
        }
        return String.format(
            "%s Error has occured: %n%n"+
            "       %s %n%n"+
            "%s at %d:%d",
            type.toString(),dataLine,errorMsg,row,col
        );
    }
    public Throwable generateError(){
        Throwable t = new Throwable(this.toString());
        return t;
    }
}
