import java.util.ArrayList;
public class Logger<T>{
    ArrayList<Log> logs;
    public Logger(){
        logs = new ArrayList<Log>();
    }
    public void addLog(Log nlog){
        logs.add(nlog);
    }
    public boolean isEmpty(){
        return logs.isEmpty();
    }
    public void printTimeLogs(TimeFormat format){
        int count = 1;
        for (Log clog : logs) {
            if(clog instanceof TimeLog l){
                System.out.println("Log "+count+"::"+l.toString(format));
                count++;
            }
        }
    }
    public void clearLogs(){
        logs.clear();
    }
    public void printErrorLogs(){
        for (Log clog : logs) {
            if(clog instanceof ErrorLog){
                System.out.println(clog.toString());

            }
        }
    }
}
