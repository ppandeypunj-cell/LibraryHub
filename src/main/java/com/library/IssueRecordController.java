
package com.library;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@RestController
@RequestMapping("/api/issue-records")
@CrossOrigin
public class IssueRecordController {

    private final IssueRecordManagement management =
            new IssueRecordManagement();

    // ISSUE BOOK
    @PostMapping("/issue")
    public String issueBook(@RequestBody IssueRequest request) {

        if (request == null || request.studentId <= 0 ||
                request.bookId <= 0) {
            return "Invalid Student ID or Book ID!";
        }

        return management.issueBook(
                request.studentId, request.bookId
        );
    }

    // RETURN BOOK
    @PutMapping("/return/{bookId}")
    public String returnBook(@PathVariable int bookId) {

        if (bookId <= 0) {
            return "Invalid Book ID!";
        }

        return management.returnBook(bookId);
    }

    // GET ALL ISSUE RECORDS WITH LIVE FINE
    @GetMapping
    public List<IssueRecord> getAllIssueRecords() {

        List<IssueRecord> records = new ArrayList<>();

        String sql =
                "SELECT ir.record_id, ir.student_id, ir.book_id, " +
                        "s.student_name, b.book_name, ir.issue_date, " +
                        "ir.return_date, ir.due_date, " +

                        "CASE WHEN ir.return_date IS NULL " +
                        "THEN GREATEST(DATEDIFF(CURRENT_DATE, " +
                        "COALESCE(ir.due_date, " +
                        "DATE_ADD(ir.issue_date, INTERVAL 14 DAY))), 0) * 5 " +
                        "ELSE ir.fine_amount END AS fine_amount, " +

                        "CASE WHEN ir.return_date IS NULL " +
                        "AND CURRENT_DATE > COALESCE(ir.due_date, " +
                        "DATE_ADD(ir.issue_date, INTERVAL 14 DAY)) " +
                        "THEN 'PENDING' " +
                        "WHEN ir.return_date IS NULL THEN 'NOT_REQUIRED' " +
                        "ELSE ir.fine_status END AS fine_status, " +

                        "CASE WHEN ir.return_date IS NULL THEN 'Issued' " +
                        "ELSE 'Returned' END AS status " +

                        "FROM issue_records ir " +
                        "JOIN students s ON ir.student_id = s.student_id " +
                        "JOIN books b ON ir.book_id = b.book_id " +
                        "ORDER BY ir.record_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                IssueRecord record = new IssueRecord();

                record.recordId = rs.getInt("record_id");
                record.studentId = rs.getInt("student_id");
                record.bookId = rs.getInt("book_id");
                record.studentName = rs.getString("student_name");
                record.bookName = rs.getString("book_name");
                record.issueDate = rs.getString("issue_date");
                record.returnDate = rs.getString("return_date");
                record.dueDate = rs.getString("due_date");

                if (record.returnDate == null) {
                    record.returnDate = "-";
                }

                record.fineAmount = rs.getBigDecimal("fine_amount");
                record.fineStatus = rs.getString("fine_status");
                record.status = rs.getString("status");

                records.add(record);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    // REQUEST CLASS
    public static class IssueRequest {
        public int studentId;
        public int bookId;
    }

    // RESPONSE CLASS
    public static class IssueRecord {
        public int recordId;
        public int studentId;
        public int bookId;
        public String studentName;
        public String bookName;
        public String issueDate;
        public String returnDate;
        public String dueDate;
        public BigDecimal fineAmount;
        public String fineStatus;
        public String status;
    }
}
