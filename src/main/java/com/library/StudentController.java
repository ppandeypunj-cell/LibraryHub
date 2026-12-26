package com.library;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@CrossOrigin
public class StudentController {
    @GetMapping
    public java.util.List<Student> getAllStudents() {

        java.util.List<Student> students = new java.util.ArrayList<>();

        String query = "SELECT * FROM students";

        try (java.sql.Connection con = DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(query);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                students.add(student);
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        return students;
    }
    @PostMapping
    public String addStudent(@RequestBody Student student) {

        if (student.studentId <= 0 ||
                student.studentName == null ||
                student.studentName.trim().isEmpty() ||
                student.email == null ||
                !student.email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") ||
                student.phone == null ||
                !student.phone.matches("[0-9]{10}")) {

            return "Invalid student details!";
        }

        String query = "INSERT INTO students VALUES (?, ?, ?, ?)";

        try (java.sql.Connection con = DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, student.studentId);
            ps.setString(2, student.studentName);
            ps.setString(3, student.email);
            ps.setString(4, student.phone);

            ps.executeUpdate();

            return "Student added successfully!";

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            return "Student ID already exists!";

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            return "Error adding student!";
        }
    }
    @PutMapping("/{id}")
    public String updateStudent(@PathVariable int id,
                                @RequestBody Student student) {

        if (student.studentName == null ||
                student.studentName.trim().isEmpty() ||
                student.email == null ||
                !student.email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") ||
                student.phone == null ||
                !student.phone.matches("[0-9]{10}")) {

            return "Invalid student details!";
        }

        String query = "UPDATE students SET student_name = ?, email = ?, phone = ? WHERE student_id = ?";

        try (java.sql.Connection con = DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, student.studentName);
            ps.setString(2, student.email);
            ps.setString(3, student.phone);
            ps.setInt(4, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return "Student updated successfully!";
            } else {
                return "Student not found!";
            }

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            return "Error updating student!";
        }
    }
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable int id) {

        String query = "DELETE FROM students WHERE student_id = ?";

        try (java.sql.Connection con = DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                return "Student deleted successfully!";
            } else {
                return "Student not found!";
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            return "Cannot delete student because issue history exists!";

        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            return "Error deleting student!";
        }
    }

}