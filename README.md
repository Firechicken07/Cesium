# Cesium

# IMPORTANT  
Compiler is currently in a transition state from generating NASM win64x86 to C. So most features that are implemented won't work for bit.  
I am actively working on it, slowly.

## Currently Working Features:  
Arithmetic operations `+,-,*,/`   
Print Statements  
Variable Declaration  
Leave Statements  
Implied Variable Types  
Zero Arguments Function  

## Current User Features:  
Configuration Settings  
Logs for both info, time and errors  
Auto Complier for C code  

## Future Implementations:  
Multiple File Compilation  
Better Error Logs  
User Defined Types  
More Configuration options  

# How to Run
 ### On VSCode
 Click the run button, in the top left while in the main.java file. A Terminal should pop up and you will be greeted with a `>`.  
 ### In a Terminal Like Bash  
 Run javac *.java, then run java main.java and you should see a `>`.  

 You can run `--h` or `help` for a list of command but I will also display what they do here as well.
 
 #### List of Commands  
 `--h, help` Display list of commands  
 `--c, config` Displays configurable options  
 `compile [target file path]` attempts to compile the given target file  
 `exit` quits the program  
 
 If you go into the config, a list of options will display, below is what do and available options  
 To Choose a config, type the number  
 You also back out of config by typing `r` or `return`  
 #### Config Options  
 `DefaultTimeFormat`: When A Time log is displayed, it will use this option to decide how to display it  
 Default: `Simple`  
 Options: `Simple`, `Second`, `Simpler`  
 
 `ErrorLogTell`: When an Error Log is Logged It will print statement saying so  
 Default: `false`  
 Options: `false`, `true`  
 
 `DisplayTimeLogWithoutAsk`: At the end of compilation if `false` is display the time it took to compile at each step  
 Default: `true`  
 Options: `false`, `true`  
 
 `TimeLogPrompt`: At the end of compilation you get an option to display time logs  
 Default: `false`  
 Options: `false`, `true`  
 
 After choosing your target file, you can run `compile [target file path]` and it attempt to compile.  
 If an error occurs, no .exe file will be created and you will get a list of errors telling the problems that it found.  
 If no error occurs, you can should get an exit code and you can run the program with output/.\program.exe.  
 ## Example Compilations
 Do --h, for help  
 \>compile main.csm  
   
Do --h, for help  
 \>compile test.csm  
 Syntax Error Occurred At ...  
   

Do --h, for help  
\>Config  
1: DefaultTimeFormat = simple  
2: ErrorLogTell = false  
3: DisplayTimeLogWithoutAsk = true  
4: TimeLogPrompt = false  
\>4  
false/true > [User Input]  
  
Do --h, for help  
\>compile test1.csm  
## Other Notes  
All `.csm` files require a main function declaration as an entry point
