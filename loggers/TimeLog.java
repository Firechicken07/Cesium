public class TimeLog extends Log{
    private String name;
    private long start;
    private long end;
    private boolean canLog;
    public TimeLog(){
        name = "Log";
        start = System.currentTimeMillis();
        end = 0;
        canLog = true;
    }
    public TimeLog(String logName){
        name = logName;
        start = System.currentTimeMillis();
        end = 0;
        canLog = true;
    }
    public TimeLog(boolean startLoggingNow){
        name = "Log";
        if(startLoggingNow){
            start = System.currentTimeMillis();
        }
        else{
            start = 0;
        }
        end = 0;
        canLog = true;
    }
    public TimeLog(String logName,boolean startLoggingNow){
        name = logName;
        if(startLoggingNow){
            start = System.currentTimeMillis();
        }
        else{
            start = 0;
        }
        end = 0;
        canLog = true;
    }
    public void logStart(){     
        start = System.currentTimeMillis();
    }
    public void logEnd(){
        end = System.currentTimeMillis();
    }
    public void log(boolean tell){
        if(!canLog){
            System.out.println("Cannot log anymore times");
            return;
        }
        if(start == 0 && tell){
            logStart();
            System.out.println("Logged Start Time");
            return;
        }
        else if(start == 0 && !tell){
            logStart();
            return;
        }
        if(end == 0 && tell){
            System.out.println("Logged End Time");
            logEnd();
            canLog = false;
            return;
        }
        else if(end == 0 && !tell){
            logEnd();
            canLog = false;
            return;
        }
        
    }
    public long diff(){
        return end-start;
    }
    public long diff(long currentTime){
        return currentTime - start;
    }
    @Override
    public String toString(){
        if(start == 0 && end == 0){
            return "Nothing has been logged";
        }
        if(end == 0 ){
            
            return String.format(
            "%s: Time Log Status%n"+
            "----------------------------------- %n"+
            "Start Time: %d %n ms"+
            "End Time: Log time not logged %n ms"+
            "Time Taken (So far): %d ms%n"+
            "-----------------------------------"
            ,name, start, (diff(System.currentTimeMillis())));
        }
        return String.format(
            "%s: Time Log Status%n"+
            "----------------------------------- %n"+
            "Start Time: %d %n ms"+
            "End Time: %d %n ms"+
            "Time Taken: %d ms%n"+
            "----------------------------------- "
            ,name, start, end,diff());
    }
    
    public String toString(TimeFormat format){
        if(canLog){
            return "Log must be filled out to change format.";
        }
        if(format == TimeFormat.second){
            return String.format(
            "%s: Time Log Status%n"+
            "----------------------------------- %n"+
            "Start Time: %d %n ms"+
            "End Time: %d %n ms"+
            "Time Taken: %.5f sec%n"+
            "----------------------------------- "
            ,name, start, end,((float)diff())/1000);
        }
        if(format == TimeFormat.simple){
            return String.format(
            "%s: Time Log Status%n"+
            "----------------------------------- %n"+
            "Time Taken: %d ms%n"+
            "----------------------------------- "
            ,name, diff());
        }
        if(format == TimeFormat.simpler){
            return String.format(
            "%s: %d ms"
            ,name, diff());
        }
        return this.toString();
    }
}
