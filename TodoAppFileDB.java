import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

/**
 * Todo application using only a local file-based “database”.
 *
 * Why this exists:
 * Your Java environment currently does not have an SQLite JDBC driver jar,
 * so the SQLite version cannot run.
 *
 * This implementation persists todos to:
 *   todo-db.txt  (in the project folder)
 *
 * Format (one record per line):
 *   id|isDone|title
 */
public class TodoAppFileDB {

    private static final Scanner sc = new Scanner(System.in);
    private static final Path DB_PATH = Paths.get("todo-db.txt"); // created in current working dir

    public static void main(String[] args) {
        System.out.println("\n=== TODO APP (Database Only - FileDB - No external jars) ===\n");

        try {
            if (Files.notExists(DB_PATH)) {
                Files.createFile(DB_PATH);
            }

            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Enter choice: ");

                switch (choice) {
                    case 1 -> addTodo();
                    case 2 -> listTodos();
                    case 3 -> toggleDone();
                    case 4 -> updateTitle();
                    case 5 -> deleteTodo();
                    case 6 -> running = false;
                    default -> System.out.println("[ERROR] Invalid choice. Try again.");
                }

                System.out.println();
            }

            System.out.println("Bye!");

        } catch (IOException e) {
            System.out.println("[ERROR] FileDB error: " + e.getMessage());
        } finally {
            sc.close();
        }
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

    private static List<TodoRecord> loadTodos() throws IOException {
        List<TodoRecord> out = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(DB_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // id|isDone|title
                String[] parts = line.split("\\|", 3);
                if (parts.length < 3) continue;

                int id = parseIntSafe(parts[0]);
                int isDone = parseIntSafe(parts[1]);
                String title = parts[2];

                out.add(new TodoRecord(id, isDone == 1, title));
            }
        }

        return out;
    }

    private static void saveTodos(List<TodoRecord> todos) throws IOException {
        // overwrite file
        try (BufferedWriter bw = Files.newBufferedWriter(DB_PATH, StandardCharsets.UTF_8)) {
            for (TodoRecord t : todos) {
                bw.write(t.id + "|" + (t.done ? 1 : 0) + "|" + sanitize(t.title));
                bw.newLine();
            }
        }
    }

    private static String sanitize(String s) {
        // avoid breaking the delimiter
        return s.replace("|", " ").trim();
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static void addTodo() throws IOException {
        String title = readNonEmptyString("Enter todo title: ");

        List<TodoRecord> todos = loadTodos();
        int nextId = 1;
        for (TodoRecord t : todos) {
            if (t.id >= nextId) nextId = t.id + 1;
        }

        todos.add(new TodoRecord(nextId, false, title));
        saveTodos(todos);
        System.out.println("[SUCCESS] Todo added (id=" + nextId + ").");
    }

    private static void listTodos() throws IOException {
        List<TodoRecord> todos = loadTodos();
        if (todos.isEmpty()) {
            System.out.println("No todos found.");
            return;
        }
        for (TodoRecord t : todos) {
            System.out.printf("%d. [%s] %s%n", t.id, (t.done ? "X" : " "), t.title);
        }
    }

    private static void toggleDone() throws IOException {
        int id = readInt("Enter todo id: ");

        List<TodoRecord> todos = loadTodos();
        for (TodoRecord t : todos) {
            if (t.id == id) {
                t.done = !t.done;
                saveTodos(todos);
                System.out.println("[SUCCESS] Todo updated.");
                return;
            }
        }

        System.out.println("[ERROR] Todo id not found.");
    }

    private static void updateTitle() throws IOException {
        int id = readInt("Enter todo id: ");
        String title = readNonEmptyString("Enter new title: ");

        List<TodoRecord> todos = loadTodos();
        for (TodoRecord t : todos) {
            if (t.id == id) {
                t.title = title;
                saveTodos(todos);
                System.out.println("[SUCCESS] Title updated.");
                return;
            }
        }

        System.out.println("[ERROR] Todo id not found.");
    }

    private static void deleteTodo() throws IOException {
        int id = readInt("Enter todo id: ");

        List<TodoRecord> todos = loadTodos();
        boolean removed = false;

        for (Iterator<TodoRecord> it = todos.iterator(); it.hasNext(); ) {
            TodoRecord t = it.next();
            if (t.id == id) {
                it.remove();
                removed = true;
                break;
            }
        }

        if (!removed) {
            System.out.println("[ERROR] Todo id not found.");
            return;
        }

        saveTodos(todos);
        System.out.println("[SUCCESS] Todo deleted.");
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int v = Integer.parseInt(sc.nextLine().trim());
                return v;
            } catch (Exception e) {
                System.out.println("[ERROR] Enter a whole number.");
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

    private static class TodoRecord {
        int id;
        boolean done;
        String title;

        TodoRecord(int id, boolean done, String title) {
            this.id = id;
            this.done = done;
            this.title = title;
        }
    }
}

