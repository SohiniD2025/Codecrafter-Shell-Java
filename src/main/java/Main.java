import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        
        Scanner scanner = new Scanner(System.in);
        while(true){

            System.out.print("$ ");
            String command = scanner.nextLine();
            System.out.print(command + ": command not found");
            
        }
    }
}
