import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * MainApp.java
 * Entry point for the Student Management System.
 *
 * Responsibilities:
 *   • Render the interactive console menu
 *   • Read and validate user input
 *   • Delegate all business operations to StudentService
 *   • Handle exceptions gracefully so the app never crashes on bad input
 */
public class MainApp {

    // ── Shared resources ──────────────────────────────────────────────────────
    private static final Scanner        sc      = new Scanner(System.in);
    private static final StudentService service = new StudentService();

    // ═════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ═════════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("  Enter your choice: ");

            switch (choice) {
                case 1  -> addStudent();
                case 2  -> viewAllStudents();
                case 3  -> searchStudent();
                case 4  -> updateStudent();
                case 5  -> deleteStudent();
                case 6  -> sortStudents();
                case 7  -> { running = false; exit(); }
                default -> System.out.println("\n  [ERROR] Invalid choice. Please enter 1-7.\n");
            }
        }

        sc.close();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  MENU RENDERING
    // ═════════════════════════════════════════════════════════════════════════

    private static void printBanner() {
        System.out.println("""

        ╔══════════════════════════════════════════════════════╗
        ║        STUDENT  MANAGEMENT  SYSTEM  v1.0             ║
        ║        Powered by Core Java & Collections API        ║
        ╚══════════════════════════════════════════════════════╝
        """);
    }

    private static void printMenu() {
        System.out.println("""
        ┌─────────────────────────────────────┐
        │            MAIN  MENU               │
        ├─────────────────────────────────────┤
        │  1. Add Student                     │
        │  2. View All Students               │
        │  3. Search Student by ID            │
        │  4. Update Student Details          │
        │  5. Delete Student                  │
        │  6. Sort Students                   │
        │  7. Exit                            │
        └─────────────────────────────────────┘""");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  1. ADD STUDENT
    // ═════════════════════════════════════════════════════════════════════════

    private static void addStudent() {
        System.out.println("\n  ── Add New Student ──────────────────────────");

        int    id     = readInt   ("  Student ID   : ");
        String name   = readString("  Name         : ");
        String course = readString("  Course       : ");
        double fee    = readDouble("  Fee (₹)      : ");

        boolean added = service.addStudent(id, name, course, fee);

        if (added) {
            System.out.printf("%n  [SUCCESS] Student '%s' (ID: %d) added successfully.%n%n",
                    name, id);
        } else {
            System.out.printf("%n  [ERROR] Student ID %d already exists. " +
                    "Please use a unique ID.%n%n", id);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  2. VIEW ALL STUDENTS
    // ═════════════════════════════════════════════════════════════════════════

    private static void viewAllStudents() {
        System.out.println("\n  ── All Student Records ──────────────────────");
        service.viewAllStudents();
        System.out.println();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  3. SEARCH STUDENT BY ID
    // ═════════════════════════════════════════════════════════════════════════

    private static void searchStudent() {
        System.out.println("\n  ── Search Student ───────────────────────────");
        int     id = readInt("  Enter Student ID to search: ");
        Student s  = service.searchById(id);

        if (s != null) {
            System.out.println("\n  [FOUND] Student details:");
            service.printSingleStudent(s);
        } else {
            System.out.printf("%n  [NOT FOUND] No student with ID %d exists.%n", id);
        }
        System.out.println();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  4. UPDATE STUDENT
    // ═════════════════════════════════════════════════════════════════════════

    private static void updateStudent() {
        System.out.println("\n  ── Update Student Details ───────────────────");
        int id = readInt("  Enter Student ID to update: ");

        // Verify the student exists before asking for new values
        Student existing = service.searchById(id);
        if (existing == null) {
            System.out.printf("%n  [ERROR] No student found with ID %d.%n%n", id);
            return;
        }

        System.out.println("\n  Current details:");
        service.printSingleStudent(existing);

        System.out.println("\n  Enter new details (leave blank to keep current value):");

        String newName = readStringOptional(
                "  New Name   [" + existing.getName()   + "]: ");
        String newCourse = readStringOptional(
                "  New Course [" + existing.getCourse() + "]: ");
        double newFee = readDoubleOptional(
                "  New Fee    [" + existing.getFee()    + "]: ", existing.getFee());

        // Use existing value if user pressed Enter without input
        if (newName.isEmpty())   newName   = existing.getName();
        if (newCourse.isEmpty()) newCourse = existing.getCourse();

        service.updateStudent(id, newName, newCourse, newFee);
        System.out.printf("%n  [SUCCESS] Student ID %d updated successfully.%n%n", id);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  5. DELETE STUDENT
    // ═════════════════════════════════════════════════════════════════════════

    private static void deleteStudent() {
        System.out.println("\n  ── Delete Student ───────────────────────────");
        int id = readInt("  Enter Student ID to delete: ");

        // Show record before deletion so user knows what will be removed
        Student s = service.searchById(id);
        if (s == null) {
            System.out.printf("%n  [ERROR] No student found with ID %d.%n%n", id);
            return;
        }

        System.out.println("\n  Record to be deleted:");
        service.printSingleStudent(s);

        String confirm = readString("\n  Confirm deletion? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            service.deleteStudent(id);
            System.out.printf("%n  [SUCCESS] Student ID %d has been deleted.%n%n", id);
        } else {
            System.out.println("\n  [CANCELLED] Delete operation aborted.\n");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  6. SORT STUDENTS
    // ═════════════════════════════════════════════════════════════════════════

    private static void sortStudents() {
        System.out.println("""

          ── Sort Options ──────────────────────────────
            1. Sort by Name (A → Z)
            2. Sort by Fee  (Low → High)""");

        int sortChoice = readInt("  Choose sort option: ");
        switch (sortChoice) {
            case 1  -> service.sortByName();
            case 2  -> service.sortByFee();
            default -> System.out.println("\n  [ERROR] Invalid sort option.");
        }
        System.out.println();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  7. EXIT
    // ═════════════════════════════════════════════════════════════════════════

    private static void exit() {
        System.out.println("""

        ╔══════════════════════════════════════════════════════╗
        ║   Thank you for using the Student Management System  ║
        ║                   Goodbye! 👋                        ║
        ╚══════════════════════════════════════════════════════╝
        """);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  INPUT HELPERS  (with full exception handling)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Repeatedly prompts until a valid integer is entered.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = sc.nextInt();
                sc.nextLine();          // consume trailing newline
                if (value <= 0) {
                    System.out.println("  [ERROR] Value must be a positive integer.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();          // flush bad token
                System.out.println("  [ERROR] Invalid input — please enter a whole number.");
            }
        }
    }

    /**
     * Repeatedly prompts until a positive double is entered.
     */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = sc.nextDouble();
                sc.nextLine();
                if (value < 0) {
                    System.out.println("  [ERROR] Fee cannot be negative.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [ERROR] Invalid input — please enter a numeric value.");
            }
        }
    }

    /**
     * Reads an optional double; returns {@code defaultValue} if the user
     * presses Enter without typing anything.
     */
    private static double readDoubleOptional(String prompt, double defaultValue) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return defaultValue;
            try {
                double value = Double.parseDouble(input);
                if (value < 0) {
                    System.out.println("  [ERROR] Fee cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  [ERROR] Invalid input — please enter a numeric value.");
            }
        }
    }

    /**
     * Reads a non-empty string; re-prompts if the user submits blank input.
     */
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("  [ERROR] This field cannot be empty.");
        }
    }

    /**
     * Reads an optional string; returns empty string if the user presses Enter.
     */
    private static String readStringOptional(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}