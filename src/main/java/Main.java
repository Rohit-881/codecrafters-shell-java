import java.util.Scanner;
import java.io.File;
import java.util.Set;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        Set<String> builtins = Set.of(
            "echo", "exit", "type","pwd"
        );
        Path currentDirectory = Paths.get(System.getProperty("user.dir"));

        while (true) {
            System.out.print("$ ");

            String input = sc.nextLine();
            String[] parts = input.trim().split("\\s+");
            String command = parts[0];
            String home = System.getenv("HOME");

            // exit builtin
            if (command.equals("exit")) {
                break;
            }
            // echo builtin
            else if (command.equals("echo")) {
                System.out.println(input.substring(5));
                continue;
            } 
            // type builtin
            else if (command.equals("type")) {
                String target = parts[1];

                // check builtin first
                if(builtins.contains(target)){
                    System.out.println(target + " is a shell builtin");
                    continue;
                }

                //Search PATH

                String pathEnv = System.getenv("PATH");
                String[] directories = pathEnv.split(File.pathSeparator);
                boolean found = false;

                for(String directory : directories){
                    File file = new File(directory,target);
                    if(file.exists() && file.canExecute()){
                        System.out.println(target + " is " + file.getAbsolutePath());
                        found = true;
                        break;
                    }            
                }
                if(!found) {
                    System.out.println(target + ": not found");
                }

                // if (target.equals("echo") ||
                //         target.equals("exit") ||
                //         target.equals("type")) {
                //     System.out.println(target + " is a shell builtin");
                // } else {
                //     System.out.println(target + ": not found");
                // }

            } 
            // pwd command
            else if(command.equals("pwd")){
                System.out.println(currentDirectory.toAbsolutePath());
            }
            // cd command
            else if(command.equals("cd")){
                String target = parts[1];
                Path newPath;

                if(target.equals("~")){
                    newPath = Paths.get(System.getenv("HOME"));
                }
                else if(Paths.get(target).isAbsolute()){
                    newPath = Paths.get(target);
                } else{
                    newPath = currentDirectory.resolve(target);
                }
                newPath = newPath.normalize();

                if(Files.isDirectory(newPath)){
                    currentDirectory = newPath.toAbsolutePath().normalize();
                } else {
                    System.out.println("cd: " + target + ": No such file or directory");
                }
            }

            // unknown command
            else {
                // System.out.println(input + ": command not found");
                String pathEnv = System.getenv("PATH");
                String[] directories = pathEnv.split(File.pathSeparator);

                boolean found = false;
                for(String directory : directories){
                    File file = new File(directory,command);
                    if(file.exists() && file.canExecute()){
                        found = true;
                        
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        //Run from the directory where the executable was found
                        pb.directory(new File(directory));

                        // child process uses same terminal
                        pb.inheritIO();
                        Process process = pb.start();

                        //wait until process finishes
                        process.waitFor();
                        break;
                    }
                }
                if(!found){
                    System.out.println(command + ": command not found");
                }


            }
        }
    }
}
