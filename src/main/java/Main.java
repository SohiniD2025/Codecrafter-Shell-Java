import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        
        Scanner scanner = new Scanner(System.in);
        File currentDirectory = new File(System.getProperty("user.dir"));
        while(true){

            System.out.print("$ ");
            String command = scanner.nextLine();

            List<String> partsList = new ArrayList<>();
            StringBuilder current = new StringBuilder();
            boolean inSingleQuote = false;
            boolean inDoubleQuote = false;
            boolean escapeNext =false;

            for (char c : command.toCharArray()) {
                if(escapeNext){
                    if(inDoubleQuote){
                        if(c=='"' ||c=='\\'){
                            current.append(c);
                        }else{
                            current.append('\\');
                            current.append(c);
                        }
                    }else{
                        current.append(c);
                    }
                    escapeNext = false;
                    continue;
                }

                if(c=='\\' && !inSingleQuote){
                    escapeNext=true;
                    continue;
                }
                if (c == '\'' && !inDoubleQuote) {
                    inSingleQuote = !inSingleQuote;
                }
                else if (c == '"' && !inSingleQuote) {
                    inDoubleQuote = !inDoubleQuote;
                }
                 else if (c == ' ' && !inSingleQuote && !inDoubleQuote) {
                    if (current.length() > 0) {
                        partsList.add(current.toString());
                        current.setLength(0);
                    }
                } else {
                    current.append(c);
                }
            }

            if (current.length() > 0) {
                partsList.add(current.toString());
            }
            if (partsList.isEmpty()) {
                continue;
            }

            String[] parts = partsList.toArray(new String[0]);
            String executable = parts[0];


            if (command.equals("exit")) {
                break;
            }

            if (parts[0].equals("echo")) {
                for (int i = 1; i < parts.length; i++) {
                    if (i > 1) {
                        System.out.print(" ");
                    }
                    System.out.print(parts[i]);
                }
                System.out.println();
                continue;
            }

            else if(command.equals("pwd")){
                System.out.println(currentDirectory.getCanonicalPath());
                continue;
            }

            else if (command.startsWith("cd ")) {
                String path = command.substring(3).trim();
                if (path.equals("~")) {
                    path = System.getenv("HOME");
                }

                File dir;

                if(new File(path).isAbsolute()){
                    dir = new File(path);
                }
                else{
                    dir = new File(currentDirectory,path);
                }

                dir=dir.getCanonicalFile();
                if(dir.exists() && dir.isDirectory()){
                    currentDirectory = dir;
                }
                else {
                    System.out.println("cd: " + path + ": No such file or directory");
                }

                continue;
            }
            
            if(command.startsWith("type ")){
                 String cmd = command.substring(5);

                if (cmd.equals("echo") ||
                    cmd.equals("exit") ||
                     cmd.equals("pwd") ||
                    cmd.equals("type")) {

                    System.out.println(cmd + " is a shell builtin");
                }

                else{
                    String path = System.getenv("PATH");     
                    String[] directories = path.split(":");   

                    boolean found = false;                   
                    for (String dir : directories) {       
                        File file = new File(dir, cmd);

                        if (file.exists() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }
                continue;
            }
            
            

            String path = System.getenv("PATH");
            String[] directories = path.split(":");

            boolean found = false;

            for(String dir : directories){
                File file = new File(dir,executable);

                if(file.exists() && file.canExecute()){
                    ProcessBuilder pb = new ProcessBuilder(parts);
                    pb.inheritIO();
                    Process process= pb.start();
                    process.waitFor();

                    found = true;
                    break;
                }
            }

            if(!found){
                System.out.println(executable + ": command not found");
            }

        }
    }
}
