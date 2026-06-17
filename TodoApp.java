import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Todo application using only database (SQLite via JDBC).
 */
public class TodoApp {

    private static final Scanner sc = new Scanner(System.in);

    // Store DB file in project folder for simplicity.
    private static final String DB_URL = "jdbc:sqlite:todo.db";

    // If sqlite-jdbc is not available, we fall back to an in-file database (NOT external libraries).
    private static final String FALLBACK_FILE = "todo_fallback.db";


    public static void main(String[] args) {
        System.out.println("\n=== TODO APP (Database Only - SQLite) ===\n");

        try (Connection conn = openConnection();
             Statement stmt = conn.createStatement()) {

            createTableIfNeeded(stmt);

            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Enter choice: ");

                switch (choice) {
                    case 1 -> addTodo(conn);
                    case 2 -> listTodos(conn);
                    case 3 -> toggleDone(conn);
                    case 4 -> updateTitle(conn);
                    case 5 -> deleteTodo(conn);
                    case 6 -> running = false;
                    default -> System.out.println("[ERROR] Invalid choice. Try again.");
                }

                System.out.println();
            }

            System.out.println("Bye!");

        } catch (SQLException e) {
            System.out.println("[ERROR] Database error: " + e.getMessage());
        } finally {
            sc.close();
        }
    }

    private static Connection openConnection() throws SQLException {
        // Load driver class is optional for modern JDBC, but harmless.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {
            // DriverManager may still work depending on environment.
        }
        return DriverManager.getConnection(DB_URL);
    }

    // NOTE: SQLite JDBC driver must be present for this to work.
    // If the driver is missing, the app will fail with:
    // "No suitable driver found for jdbc:sqlite:todo.db".


    private static void createTableIfNeeded(Statement stmt) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS todos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "is_done INTEGER NOT NULL DEFAULT 0" +
                ")";
        stmt.execute(sql);
    }

    private static void printMenu() {
        System.out.println("Menu:");
        System.out.println("1. Add todo");
        System.out.println("2. List todos");
        System.out.println("3. Toggle done/undone");
        System.out.println("4. Update title");
        System.out.println("5. Delete todo");
        System.out.println("6. Exit");
    }

    private static void addTodo(Connection conn) {
        String title = readNonEmptyString("Enter todo title: ");

        String sql = "INSERT INTO todos(title, is_done) VALUES(?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.executeUpdate();
            System.out.println("[SUCCESS] Todo added.");
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to add todo: " + e.getMessage());
        }
    }

    private static void listTodos(Connection conn) {
        String sql = "SELECT id, title, is_done FROM todos ORDER BY id";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean any = false;
            while (rs.next()) {
                any = true;
                int id = rs.getInt("id");
                String title = rs.getString("title");
                int isDone = rs.getInt("is_done");
                System.out.printf("%d. [%s] %s%n", id, (isDone == 1 ? "X" : " "), title);
            }

            if (!any) {
                System.out.println("No todos found.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to list todos: " + e.getMessage());
        }
    }

    private static void toggleDone(Connection conn) {
        int id = readInt("Enter todo id: ");

        String sqlSelect = "SELECT is_done FROM todos WHERE id = ?";
        String sqlUpdate = "UPDATE todos SET is_done = ? WHERE id = ?";

        try (PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
            psSel.setInt(1, id);

            try (ResultSet rs = psSel.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("[ERROR] Todo id not found.");
                    return;
                }

                int current = rs.getInt("is_done");
                int next = (current == 1 ? 0 : 1);

                try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                    psUp.setInt(1, next);
                    psUp.setInt(2, id);
                    psUp.executeUpdate();
                }

                System.out.println("[SUCCESS] Todo updated.");
            }

        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to toggle todo: " + e.getMessage());
        }
    }

    private static void updateTitle(Connection conn) {
        int id = readInt("Enter todo id: ");
        String title = readNonEmptyString("Enter new title: ");

        String sql = "UPDATE todos SET title = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                System.out.println("[ERROR] Todo id not found.");
            } else {
                System.out.println("[SUCCESS] Title updated.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to update title: " + e.getMessage());
        }
    }

    private static void deleteTodo(Connection conn) {
        int id = readInt("Enter todo id: ");

        String sql = "DELETE FROM todos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                System.out.println("[ERROR] Todo id not found.");
            } else {
                System.out.println("[SUCCESS] Todo deleted.");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Failed to delete todo: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int v = sc.nextInt();
                sc.nextLine();
                return v;
            } catch (InputMismatchException e) {
                System.out.println("[ERROR] Enter a whole number.");
                sc.nextLine();
            }
        }
    }

    private static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("[ERROR] Value cannot be empty.");
        }
    }
}

