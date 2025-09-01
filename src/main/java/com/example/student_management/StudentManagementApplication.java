package com.example.student_management;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

// ---------------- Student Class ----------------
class Student {
    private int id;
    private String name;
    private double marks;

    public Student(int id, String name, double marks) {
        this.id = id;
        this.name = name;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Marks: " + marks;
    }
}

// ---------------- DB Connection ----------------
class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/studentdb";
    private static final String USER = "smsuser";      // your new user
    private static final String PASSWORD = "sms123";   // password


    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb", "smsuser", "sms123");
            // System.out.println("✅ Database connected!");
            return conn;
        } catch (SQLException e) {
            System.out.println("❌ DB connection failed: " + e.getMessage());
            return null;
        }
    }
}

// ---------------- StudentDAO ----------------
class StudentDAO {

    // Add student
    public void addStudent(Student student) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;  // ✅ Stop if DB connection failed

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (id, name, marks) VALUES (?, ?, ?)")) {
            ps.setInt(1, student.getId());
            ps.setString(2, student.getName());
            ps.setDouble(3, student.getMarks());
            ps.executeUpdate();
            System.out.println("✅ Student added successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }


    // Remove student
    public void removeStudent(int id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            if (affected > 0) System.out.println("✅ Student removed!");
            else System.out.println("❌ Student not found!");
        } catch (SQLException e) {
            System.out.println("❌ Error deleting: " + e.getMessage());
        }
    }

    // Update student
    public void updateStudent(Student s) {
        String sql = "UPDATE students SET name=?, marks=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, s.getName());
            stmt.setDouble(2, s.getMarks());
            stmt.setInt(3, s.getId());
            int affected = stmt.executeUpdate();
            if (affected > 0) System.out.println("✅ Student updated!");
            else System.out.println("❌ Student not found!");
        } catch (SQLException e) {
            System.out.println("❌ Error updating: " + e.getMessage());
        }
    }

    // Get student by ID
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id=?";
        try (Connection conn = DBConnection.getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return new Student(rs.getInt("id"), rs.getString("name"), rs.getDouble("marks"));
        } catch (SQLException e) {
            System.out.println("❌ Error fetching: " + e.getMessage());
        }
        return null;
    }

    // Get all students
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getDouble("marks")));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching: " + e.getMessage());
        }
        return list;
    }
}

// ---------------- Program Main ----------------
public class StudentManagementApplication {
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentDAO dao = new StudentDAO();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== Student Management System (MySQL + Stream API) =====");
            System.out.println("1. Add Student");
            System.out.println("2. Remove Student");
            System.out.println("3. Update Student");
            System.out.println("4. Search by ID");
            System.out.println("5. Display All Students (Sorted by Marks)");
            System.out.println("6. Display All Students (Sorted by Name)");
            System.out.println("7. Search by Marks Above");
            System.out.println("8. Search by Marks Below");
            System.out.println("9. Show Pass/Fail List");
            System.out.println("10. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> removeStudent();
                case 3 -> updateStudent();
                case 4 -> searchById();
                case 5 -> displaySortedByMarks();
                case 6 -> displaySortedByName();
                case 7 -> searchMarks(true);
                case 8 -> searchMarks(false);
                case 9 -> showPassFail();
                case 10 -> { System.out.println("Exiting..."); return; }
                default -> System.out.println("❌ Invalid choice!");
            }
        }
    }

    // Add Student
    private static void addStudent() {
        System.out.print("Enter ID: "); int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Name: "); String name = sc.nextLine();
        System.out.print("Enter Marks: "); double marks = sc.nextDouble();
        dao.addStudent(new Student(id, name, marks));
    }

    // Remove Student
    private static void removeStudent() {
        System.out.print("Enter ID to remove: "); int id = sc.nextInt();
        dao.removeStudent(id);
    }

    // Update Student
    private static void updateStudent() {
        System.out.print("Enter ID to update: "); int id = sc.nextInt();
        sc.nextLine();
        Student s = dao.getStudentById(id);
        if (s == null) { System.out.println("❌ Student not found!"); return; }

        System.out.print("Enter new Name (or press Enter to keep current): ");
        String name = sc.nextLine();
        if (!name.trim().isEmpty()) s.setName(name);

        System.out.print("Enter new Marks (-1 to keep current): ");
        double marks = sc.nextDouble();
        if (marks >= 0 && marks <= 100) s.setMarks(marks);

        dao.updateStudent(s);
    }

    // Search by ID
    private static void searchById() {
        System.out.print("Enter ID to search: "); int id = sc.nextInt();
        Student s = dao.getStudentById(id);
        if (s != null) System.out.println("Found: " + s);
        else System.out.println("❌ Student not found!");
    }

    // Display Sorted by Marks
    private static void displaySortedByMarks() {
        System.out.println("\n--- Students Sorted by Marks ---");
        dao.getAllStudents().stream()
                .sorted(Comparator.comparingDouble(Student::getMarks).reversed())
                .forEach(System.out::println);
    }

    // Display Sorted by Name
    private static void displaySortedByName() {
        System.out.println("\n--- Students Sorted by Name ---");
        dao.getAllStudents().stream()
                .sorted(Comparator.comparing(Student::getName))
                .forEach(System.out::println);
    }

    // Search by Marks Above/Below
    private static void searchMarks(boolean above) {
        System.out.print("Enter threshold marks: ");
        double threshold = sc.nextDouble();
        List<Student> filtered = dao.getAllStudents().stream()
                .filter(s -> above ? s.getMarks() > threshold : s.getMarks() < threshold)
                .collect(Collectors.toList());
        if (filtered.isEmpty()) System.out.println("❌ No students found.");
        else filtered.forEach(System.out::println);
    }

    // Show Pass/Fail List
    private static void showPassFail() {
        List<Student> all = dao.getAllStudents();
        System.out.println("\n✅ Passed Students:");
        all.stream().filter(s -> s.getMarks() >= 40).forEach(System.out::println);

        System.out.println("\n❌ Failed Students:");
        all.stream().filter(s -> s.getMarks() < 40).forEach(System.out::println);
    }
}
