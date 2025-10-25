import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class TextBasedMMS {

    private static final String FILE_PATH = "members.csv";
    private MemberManager manager = new MemberManager();
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        TextBasedMMS app = new TextBasedMMS();
        app.start();
    }

    public void start() {
        System.out.println("===== Member Management System (Text-Based Interface) =====");

        // Try to load existing members
        try {
            manager.loadFromFile(FILE_PATH);
            System.out.println("Loaded members from file successfully.\n");
        } catch (IOException e) {
            System.out.println("No file found. Creating sample file...");
            try {
                manager.createSampleFile(FILE_PATH);
                manager.loadFromFile(FILE_PATH);
                System.out.println("Sample members created and loaded.\n");
            } catch (IOException ex) {
                System.out.println("Error creating sample file: " + ex.getMessage());
            }
        }

        boolean exit = false;
        while (!exit) {
            showMenu();
            System.out.print("Enter your choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": addMember(); break;
                case "2": deleteMember(); break;
                case "3": updateMember(); break;
                case "4": searchMember(); break;
                case "5": sortMembers(); break;
                case "6": displayAllMembers(); break;
                case "7": saveMembers(); break;
                case "8": exit = true; System.out.println("Exiting program. Goodbye!"); break;
                default: System.out.println("Invalid choice. Try again."); break;
            }
        }
    }

    private void showMenu() {
        System.out.println("\n===== MENU =====");
        System.out.println("1. Add New Member");
        System.out.println("2. Delete Member");
        System.out.println("3. Update Member Details");
        System.out.println("4. Search Member");
        System.out.println("5. Sort Members");
        System.out.println("6. View All Members");
        System.out.println("7. Save to File");
        System.out.println("8. Exit");
    }

    private void addMember() {
        try {
            System.out.print("Enter member type (1=Regular, 2=Trainer): ");
            String type = sc.nextLine().trim();

            System.out.print("First Name: ");
            String first = sc.nextLine().trim();

            System.out.print("Last Name: ");
            String last = sc.nextLine().trim();

            System.out.print("Base Fee: ");
            double baseFee = readDouble(50.0);

            System.out.print("Performance Rating (0–100): ");
            double perf = readDouble(60.0);

            String id = manager.generateId();
            Member m;

            if (type.equals("2")) {
                System.out.print("Trainer Name: ");
                String trainerName = sc.nextLine().trim();
                System.out.print("Trainer Fee: ");
                double trainerFee = readDouble(20.0);
                m = new TrainerMember(id, first, last, baseFee, perf, trainerName, trainerFee);
            } else {
                m = new RegularMember(id, first, last, baseFee, perf);
            }

            manager.addMember(m);
            System.out.println("✅ Member added successfully: " + m);
        } catch (Exception e) {
            System.out.println("❌ Error adding member: " + e.getMessage());
        }
    }

    private void deleteMember() {
        System.out.print("Enter member ID to delete: ");
        String id = sc.nextLine().trim();
        boolean success = manager.deleteMemberById(id);
        if (success) System.out.println("✅ Member deleted successfully.");
        else System.out.println("❌ Member not found.");
    }

    private void updateMember() {
        System.out.print("Enter member ID to update: ");
        String id = sc.nextLine().trim();
        Member m = manager.findById(id);
        if (m == null) {
            System.out.println("❌ Member not found.");
            return;
        }
        System.out.println("Current Details: " + m);

        System.out.print("New First Name (press Enter to skip): ");
        String first = sc.nextLine().trim();
        if (first.isEmpty()) first = null;

        System.out.print("New Last Name (press Enter to skip): ");
        String last = sc.nextLine().trim();
        if (last.isEmpty()) last = null;

        System.out.print("New Base Fee (press Enter to skip): ");
        String feeStr = sc.nextLine().trim();
        Double baseFee = feeStr.isEmpty() ? null : Double.parseDouble(feeStr);

        System.out.print("New Performance Rating (press Enter to skip): ");
        String perfStr = sc.nextLine().trim();
        Double perf = perfStr.isEmpty() ? null : Double.parseDouble(perfStr);

        manager.updateMemberDetails(id, first, last, baseFee, perf);
        System.out.println("✅ Member updated successfully.");
    }

    private void searchMember() {
        System.out.print("Enter name or part of name to search: ");
        String keyword = sc.nextLine().trim();
        List<Member> results = manager.findByName(keyword);
        if (results.isEmpty()) {
            System.out.println("❌ No members found.");
        } else {
            System.out.println("\n===== Search Results =====");
            results.forEach(System.out::println);
        }
    }

    private void sortMembers() {
        System.out.println("Sort by:");
        System.out.println("1. Name");
        System.out.println("2. Performance");
        System.out.println("3. Base Fee");
        System.out.print("Enter choice: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1": manager.sortByName(); break;
            case "2": manager.sortByPerformance(); break;
            case "3": manager.sortByBaseFee(); break;
            default: System.out.println("Invalid choice."); return;
        }

        System.out.println("✅ Members sorted successfully.");
        displayAllMembers();
    }

    private void displayAllMembers() {
        List<Member> list = manager.getAllMembers();
        if (list.isEmpty()) System.out.println("No members found.");
        else list.forEach(System.out::println);
    }

    private void saveMembers() {
        try {
            manager.saveToFile(FILE_PATH);
            System.out.println("✅ Members saved successfully.");
        } catch (IOException e) {
            System.out.println("❌ Error saving file: " + e.getMessage());
        }
    }

    private double readDouble(double def) {
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (Exception e) {
            return def;
        }
    }
}
