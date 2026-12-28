import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Scanner;



public class Main {
    final static int TIMEOUTLIMIT = 2500;
    final static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args){
        ArrayList<Token> list = new ArrayList<>();
        Logger<TimeLog> logger = new Logger<>();
        Logger<ErrorLog> errLogger = new Logger<>();
        
        try {
            //File configFile = new File("config.txt");
            Path configPath = Path.of("config.txt");
            String configContent = Files.readString(configPath);
            String[] configOptions = configContent.split("\r\n");
            String path = "";
            while (true) {

                System.out.println();
                System.out.println("Do --h, for help");
                
                System.out.print(">");
                String input = scanner.nextLine();

                if(input.trim().equals("--h") || input.trim().equals("help")){
                    System.out.println("""
                        --h, help          | list of commands
                        --c, config        | list of configurables
                        compile [pathName] | compile the target file
                        exit               | exits the program
                    """);
                    System.out.print(">");
                    input = scanner.nextLine();
                }
                
                if(input.equals("exit")){
                    scanner.close();
                    return;
                }
                else if(input.contains("compile") && input.contains(".csm")){
                    path = input.substring(7).trim();
                    break;
                }
                else if(input.contains("compile")){
                    System.out.println("Usage: compile [filepath]");
                    continue;
                }
                else if(input.contains("config") ||  input.trim().equals("--c")){

                    for (int i = 0; i < configOptions.length; i++) {
                        System.out.println((i+1)+": "+configOptions[i]);
                    }

                    System.out.print(">");
                    input = scanner.nextLine();
                    
                    if(input.equals("1") ||
                    input.equals("Default Time Format")
                    ){
                        Log.printTimeFormats(true);
                        System.out.print("Select A new default format > ");
                        input = scanner.next();
                        configOptions[0] = "DefaultTimeFormat = "+input+"\n";
                    }

                    else if(input.equals("2") ||
                    input.equals("Error Log Tell")
                    ){
                        System.out.print("true/false > ");
                        input = scanner.next();
                        configOptions[1] = "ErrorLogTell = "+input+"\n";
                    }

                    else if(input.equals("3") ||
                    input.equals("Display TimeLog Without Ask")
                    ){
                        System.out.print("true/false > ");
                        input = scanner.next();
                        configOptions[2] = "DisplayTimeLogWithoutAsk = "+input+"\n";
                    }
                    else if(input.equals("4") ||
                    input.equals("Display TimeLog Without Ask")
                    ){
                        System.out.print("true/false > ");
                        input = scanner.next();
                        configOptions[3] = "TimeLogPrompt = "+input+"\n";
                    }
                    else if(input.equals("return") || input.equals("r")){
                        
                        continue;
                    }
                    scanner.nextLine();
                    continue;
                }
                
                else{
                    
                    System.out.println("Invaild Command");
                    continue;
                }
            }
            StringBuilder configBuilder = new StringBuilder();
            String timeFormat = configOptions[0].substring(configOptions[0].indexOf("=")+1).trim();
            boolean ErrorLogtell = configOptions[1].contains("true");
            boolean DisplayTimeWithoutAsk = configOptions[2].contains("true");
            boolean PromptTimeLog =  configOptions[3].contains("true");
            for(String configStr : configOptions){
                configBuilder.append(configStr+"\r\n");
            }
            Files.write(configPath, configBuilder.toString().getBytes(), StandardOpenOption.WRITE);
                        
            Path filePath = null;
            String content = "";
            try {
                filePath = Path.of(path);
                content = Files.readString(filePath);  
            } catch (Exception e) {
                System.err.println("Cannot read file: \""+filePath+"\"");
                scanner.close();
                return;
            }
             
            Lexer lexer = new Lexer(content,errLogger);
            errLogger.clearLogs();

            //Captures Total Runtime of the entire compiler
            TimeLog mainLog = new TimeLog("Main Complier Log");
            
            TimeLog lexLog = new TimeLog("Lexer Log");
            list = lexer.lex();
            if(list==null || list.isEmpty()){
                System.err.println("Could not compile file: "+filePath.toString());
                scanner.close();
                return;
            }
            lexLog.log(ErrorLogtell);
            logger.addLog(lexLog);
            //printArray(list);

            Parser parser = new Parser(list,errLogger);
            TimeLog parseLog = new TimeLog("Parser Log");
            NodeProg startNode = parser.parseProg();
            if(startNode==null){
                scanner.close();
                return;
            }
            parseLog.log(ErrorLogtell);
            logger.addLog(parseLog);

            errLogger.clearLogs();
            SemanticAnalysis semantics = new SemanticAnalysis(startNode, errLogger);
            semantics.analyzeProgram();
            errLogger.printErrorLogs();
            errLogger.clearLogs();
            Generate gen = new Generate(startNode,errLogger);
            TimeLog genLog = new TimeLog("Code Generator Log");
            String output = gen.generateProgram();
            genLog.log(ErrorLogtell);
            logger.addLog(genLog);

            File file = new File("output/generated.c");
            Files.writeString(Path.of(file.getPath()),output);
                
            ProcessBuilder CToExe = new ProcessBuilder(
                "gcc",
                "output/generated.c",
                "runtime/value.c",
                "-o",
                "output/program.exe",
                "-std=c11",
                "-Wall",
                "-Wextra"
            );
            Process process = CToExe.start();
            TimeLog gccLog = new TimeLog("GCC complier Log");
            process = CToExe.start();
            while(process.isAlive()){
                continue;
            }
            gccLog.log(ErrorLogtell);
            logger.addLog(gccLog);
            TimeLog outputLog = new TimeLog("GCC OutputExe Log");
            if(process.exitValue() != 0){
                ErrorLog errLog = new ErrorLog(ErrorType.CompileTime, "GCC Could not compile: "+path+" Exit Code: "+process.exitValue());
                System.out.println(errLog.toString());
                scanner.close();
                return;
            }
            
            ProcessBuilder exeOutput = new ProcessBuilder("output/.\\program.exe");
            long StartTime = System.currentTimeMillis();
            process = exeOutput.start();
            while(process.isAlive()){
                if(System.currentTimeMillis() % 100 == 0){
                    long currTime = System.currentTimeMillis() - StartTime;
                    if(currTime >= TIMEOUTLIMIT){
                        process.destroy();
                        ErrorLog log = new ErrorLog(ErrorType.Runtime, "Infinite Loop most likely  occured");
                        System.err.println(log.toString());
                        scanner.close();
                        return;
                    }

                }
                continue;
            }
            int exitCode = process.exitValue();
            System.out.println("Exited program with exit code: "+ exitCode); 
            outputLog.log(false);
            mainLog.log(false);
            

            logger.addLog(outputLog);
            logger.addLog(mainLog);
            
            


            //
            if(PromptTimeLog){
                if(DisplayTimeWithoutAsk){
                    logger.printTimeLogs(TimeFormat.valueOf(timeFormat));
                }
                else{
                    
                    System.out.print("Print Time Logs? > ");
                    String printLogs = scanner.nextLine();
                    if(printLogs.contains("y") && !printLogs.contains("n")){
                        System.out.println("Select A Time Format: ");
                        Log.printTimeFormats(false);
                        System.out.println("enter nothing for default");
                        System.out.print("> ");
                        String formatStr = scanner.nextLine();
                        TimeFormat format = TimeFormat.simple;
                        if(formatStr.trim().isEmpty()){
                            System.out.println(format);
                            format = TimeFormat.valueOf(timeFormat);
                        }
                        else{
                            format = TimeFormat.valueOf(formatStr);
                        }
                        logger.printTimeLogs(format);
                    }

                }
            }
            
        }   
         catch (Exception e) {      
            e.printStackTrace();
        }

        scanner.close();
  
    }
    public static void printArray(ArrayList<Token> list){
        for(Token token : list){
            System.out.println("Token Type: "+token.type+" Token Value: "+token.value);
        }
    }
    
}