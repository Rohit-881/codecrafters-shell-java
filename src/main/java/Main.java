import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        while(true){
        System.out.print("$ ");
        Scanner sc = new Scanner(System.in);

        String input = sc.nextLine();
        String [] parts = input.split(" ");
        String command = parts[0];

        // exit builtin
         if (command.equals("exit")) {
                break;
            }

            // echo builtin
            if(command.equals("echo")){
                System.out.println(input.substring(5));
                continue;
            }
        System.out.println(input + ": command not found");
        }
    }
}
