
package com.library;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class StudentManagement {

    // Add Student
    public void addStudent(Student student) {

        if (student.studentId <= 0 ||
                student.studentName == null ||
                student.studentName.trim().isEmpty() ||
                student.email == null ||
                !student.email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") ||
                student.phone == null ||
                !student.phone.matches("[0-9]{10}")) {

            System.out.println("Invalid student details!");
            return;
        }


        String query = "INSERT INTO students VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, student.studentId);
            ps.setString(2, student.studentName);
            ps.setString(3, student.email);
            ps.setString(4, student.phone);

            ps.executeUpdate();

            System.out.println("Student added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println(
                    "Student ID already exists! Use a different ID.");

        } catch (SQLException e) {
            System.out.println("Error adding student!");
            e.printStackTrace();
        }
    }

    // Display All Students
    public void displayStudents() {

        String query = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                student.displayStudent();
                System.out.println("-------------------");
            }

            if (!found) {
                System.out.println("No students found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search Student
    public void searchStudent(int id) {

        String query = "SELECT * FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("email"),
                        rs.getString("phone")
                );

                System.out.println("Student Found!");
                student.displayStudent();

            } else {
                System.out.println("Student not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update Student
    public void updateStudent(int id, String newName,
                              String newEmail, String newPhone) {

        if (newName == null || newName.trim().isEmpty() ||
                newEmail == null || newEmail.trim().isEmpty() ||
                newPhone == null || newPhone.trim().isEmpty()) {

            System.out.println("Student details cannot be empty!");
            return;
        }

        String query =
                "UPDATE students SET student_name = ?, email = ?, " +
                        "phone = ? WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, newName);
            ps.setString(2, newEmail);
            ps.setString(3, newPhone);
            ps.setInt(4, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student updated successfully!");
            } else {
                System.out.println("Student not found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete Student
    public void deleteStudent(int id) {

        String query = "DELETE FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Student not found!");
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println(
                    "Cannot delete student because issue history exists!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
