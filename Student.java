public class Student {
    private final int id;
    private String name;
    private String course;
    private double fee;

    public Student(int id, String name, String course, double fee) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.fee = fee;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Name: %s | Course: %s | Fee: ₹%.2f",
                id, name, course, fee
        );
    }
}

