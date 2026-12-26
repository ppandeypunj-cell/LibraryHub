
package com.library;

import org.springframework.web.bind.annotation.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin
public class ActivityController {

    @GetMapping
    public List<Map<String, Object>> getRecentActivities() {

        List<Map<String, Object>> activities = new ArrayList<>();

        String query =
                "SELECT * FROM (" +

                        "SELECT " +
                        "'Book Issued' AS activityType, " +
                        "CONCAT('Student ', student_id, ' issued Book ', book_id) AS description, " +
                        "issue_date AS activityDate, " +
                        "student_id AS studentId, " +
                        "NULL AS amount " +
                        "FROM issue_records " +

                        "UNION ALL " +

                        "SELECT " +
                        "'Book Returned' AS activityType, " +
                        "CONCAT('Student ', student_id, ' returned Book ', book_id) AS description, " +
                        "return_date AS activityDate, " +
                        "student_id AS studentId, " +
                        "NULL AS amount " +
                        "FROM issue_records " +
                        "WHERE return_date IS NOT NULL " +

                        "UNION ALL " +

                        "SELECT " +
                        "'Fine Paid' AS activityType, " +
                        "CONCAT('Student ', ir.student_id, ' paid fine') AS description, " +
                        "fp.payment_date AS activityDate, " +
                        "ir.student_id AS studentId, " +
                        "fp.amount AS amount " +
                        "FROM fine_payments fp " +
                        "JOIN issue_records ir ON fp.record_id = ir.record_id " +

                        "UNION ALL " +

                        "SELECT " +
                        "'Subscription Purchased' AS activityType, " +
                        "CONCAT('Student ', student_id, ' purchased ', plan_name) AS description, " +
                        "payment_date AS activityDate, " +
                        "student_id AS studentId, " +
                        "amount AS amount " +
                        "FROM subscriptions " +
                        "WHERE payment_status = 'PAID' " +

                        ") AS allActivities " +
                        "ORDER BY activityDate DESC " +
                        "LIMIT 20";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> activity = new HashMap<>();

                activity.put("activityType", rs.getString("activityType"));
                activity.put("description", rs.getString("description"));
                activity.put("activityDate", rs.getDate("activityDate"));
                activity.put("studentId", rs.getInt("studentId"));
                activity.put("amount", rs.getBigDecimal("amount"));

                activities.add(activity);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return activities;
    }
}
