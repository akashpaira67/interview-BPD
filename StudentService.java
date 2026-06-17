import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentService {

    private final List<Student> students = new ArrayList<>();

    public boolean addStudent(int id, String name, String course, double fee) {
        if (searchById(id) != null) return false;
        students.add(new Student(id, name, course, fee));
        return true;
    }

    public void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("  [INFO] No student records found.");
            return;
        }
        for (Student s : students) {
            System.out.println("  " + s);
        }
    }

    public Student searchById(int id) {
        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    public void printSingleStudent(Student s) {
        if (s == null) return;
        System.out.println("  " + s);
    }

    public boolean updateStudent(int id, String newName, String newCourse, double newFee) {
        Student s = searchById(id);
        if (s == null) return false;
        s.setName(newName);
        s.setCourse(newCourse);
        s.setFee(newFee);
        return true;
    }

    public boolean deleteStudent(int id) {
        Student s = searchById(id);
        if (s == null) return false;
        return students.remove(s);
    }

    public void sortByName() {
        students.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        viewAllStudents();
    }

    public void sortByFee() {
        students.sort(Comparator.comparingDouble(Student::getFee));
        viewAllStudents();
    }
}

