import java.io.IOException;
import java.util.List;
import java.util.Scanner;
public class StartApp {
    public static void main(String[] args) {
        System.out.println("Select Interface Mode:");
        System.out.println("1. Text-Based Interface");
        System.out.println("2. Graphical User Interface (GUI)");
        System.out.print("Enter choice (1 or 2): ");

        Scanner sc = new Scanner(System.in);
        int choice = sc.nextInt();

        if (choice == 1) {
            TextBasedMMS.main(args);
        } else if (choice == 2) {
            MainGUI.main(args);
        } else {
            System.out.println("Invalid choice. Exiting.");
        }
        sc.close();
    }
}
