import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        while (true) {
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);

            String input = sc.nextLine();
            String[] parts = input.split(" ");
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
                if (target.equals("echo") ||
                        target.equals("exit") ||
                        target.equals("type")) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    System.out.println(target + ": not found");
                }

            } 
            // unknown command
            else {
                System.out.println(input + ": command not found");
            }
        }
    }
}
