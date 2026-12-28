

abstract public class Log {
    public static void printTimeFormats(boolean Numbered){
        TimeFormat[] vals = TimeFormat.values();
        if(Numbered){
            for(int i = 0; i < vals.length; i++){
                System.out.println((i+1)+": "+vals[i].toString());
            }
        }
        else{
            for(TimeFormat format : vals){
                
                System.out.println(format.toString());
            }
        }
    }
}
enum TimeFormat{
    milli,
    second,
    simple,
    simpler,
}
enum ErrorType{
    Syntax,
    Logical,
    Runtime,
    OutOfBoundsError,
    CompileTime,
}
enum LogTypes{
    TimeFormat,
    ErrorType,
}

