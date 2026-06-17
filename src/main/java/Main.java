import java.util.Scanner;
import java.io.File;
import java.util.Set;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        Set<String> builtins = Set.of(
            "echo", "exit", "type","pwd"
        );

        while (true) {
            System.out.print("$ ");

            String input = sc.nextLine();
            String[] parts = input.trim().split("\\s+");
            String command = parts[0];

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
                System.out.println(System.getProperty("user.dir"));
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
