
package com.library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class IssueRecordManagement {

    // Check whether Student Exists
    private boolean studentExists(Connection con, int studentId)
            throws SQLException {

        String query =
                "SELECT student_id FROM students WHERE student_id = ?";

        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Check whether Book Exists
    private boolean bookExists(Connection con, int bookId)
            throws SQLException {

        String query =
                "SELECT book_id FROM books WHERE book_id = ?";

        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Issue Book
    public String issueBook(int studentId, int bookId) {

        if (studentId <= 0 || bookId <= 0) {
            return "Invalid Student ID or Book ID!";
        }

        String updateBook =
                "UPDATE books SET is_available = FALSE " +
                        "WHERE book_id = ? AND is_available = TRUE";

        String insertRecord =
                "INSERT INTO issue_records " +
                        "(student_id, book_id, issue_date, due_date) " +
                        "VALUES (?, ?, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY))";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed!";
            }

            con.setAutoCommit(false);

            try {

                if (!studentExists(con, studentId)) {
                    con.rollback();
                    return "Student ID does not exist!";
                }
                // CHECK STUDENT SUBSCRIPTION
                String subscriptionQuery =
                        "SELECT COUNT(*) FROM subscriptions " +
                                "WHERE student_id = ? " +
                                "AND payment_status = 'PAID' " +
                                "AND start_date <= CURRENT_DATE " +
                                "AND end_date >= CURRENT_DATE";

                try (PreparedStatement ps =
                             con.prepareStatement(subscriptionQuery)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) == 0) {
                            con.rollback();
                            return "No active subscription! Please purchase a subscription to issue books.";
                        }
                    }
                }

                if (!bookExists(con, bookId)) {
                    con.rollback();
                    return "Book ID does not exist!";
                }

                try (PreparedStatement ps1 =
                             con.prepareStatement(updateBook)) {

                    ps1.setInt(1, bookId);

                    int rows = ps1.executeUpdate();

                    if (rows == 0) {
                        con.rollback();
                        return "Book is already issued or unavailable!";
                    }
                }

                try (PreparedStatement ps2 =
                             con.prepareStatement(insertRecord)) {

                    ps2.setInt(1, studentId);
                    ps2.setInt(2, bookId);

                    ps2.executeUpdate();
                }

                con.commit();

                return "Book issued successfully!";

            } catch (SQLException e) {

                con.rollback();
                e.printStackTrace();

                return "Error while issuing book!";
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return "Database error while issuing book!";
        }
    }

    // Return Book

    public String returnBook(int bookId) {

        if (bookId <= 0) {
            return "Invalid Book ID!";
        }

        String updateRecord =
                "UPDATE issue_records " +
                        "SET return_date = CURRENT_DATE, " +
                        "fine_amount = GREATEST(DATEDIFF(CURRENT_DATE, due_date), 0) * 5, " +
                        "fine_status = CASE " +
                        "WHEN CURRENT_DATE > due_date THEN 'PENDING' " +
                        "ELSE 'NOT_REQUIRED' END " +
                        "WHERE book_id = ? AND return_date IS NULL";

        String updateBook =
                "UPDATE books SET is_available = TRUE WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed!";
            }

            con.setAutoCommit(false);

            try {

                if (!bookExists(con, bookId)) {
                    con.rollback();
                    return "Book ID does not exist!";
                }

                try (PreparedStatement ps1 =
                             con.prepareStatement(updateRecord)) {

                    ps1.setInt(1, bookId);

                    int rows = ps1.executeUpdate();

                    if (rows == 0) {
                        con.rollback();
                        return "This book has no active issue record!";
                    }
                }

                try (PreparedStatement ps2 =
                             con.prepareStatement(updateBook)) {

                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();
                }

                con.commit();

                return "Book returned successfully! Fine calculated.";

            } catch (SQLException e) {

                con.rollback();
                e.printStackTrace();

                return "Error while returning book!";
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return "Database error while returning book!";
        }
    }


    // Display Issue Records
    public void displayIssueRecords() {

        String query =
                "SELECT ir.record_id, s.student_name, b.book_name, " +
                        "ir.issue_date, ir.return_date, " +
                        "CASE WHEN ir.return_date IS NULL " +
                        "THEN 'Issued' ELSE 'Returned' END AS status " +
                        "FROM issue_records ir " +
                        "JOIN students s ON ir.student_id = s.student_id " +
                        "JOIN books b ON ir.book_id = b.book_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("Record ID: "
                            + rs.getInt("record_id"));

                    System.out.println("Student Name: "
                            + rs.getString("student_name"));

                    System.out.println("Book Name: "
                            + rs.getString("book_name"));

                    System.out.println("Issue Date: "
                            + rs.getDate("issue_date"));

                    System.out.println("Return Date: "
                            + rs.getDate("return_date"));

                    System.out.println("Status: "
                            + rs.getString("status"));

                    System.out.println("-------------------");
                }

                if (!found) {
                    System.out.println("No issue records found!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
