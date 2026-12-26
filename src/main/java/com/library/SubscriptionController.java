
package com.library;

import org.springframework.web.bind.annotation.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@CrossOrigin
public class SubscriptionController {

    private final SubscriptionManagement management =
            new SubscriptionManagement();

    // ADD SUBSCRIPTION
    @PostMapping("/add")
    public String addSubscription(
            @RequestBody SubscriptionRequest request) {

        if (request == null || request.studentId <= 0
                || request.planName == null) {
            return "Invalid subscription details!";
        }

        return management.addSubscription(
                request.studentId, request.planName
        );
    }
    // GET ALL SUBSCRIPTIONS
    @GetMapping
    public List<SubscriptionRecord> getAllSubscriptions() {

        List<SubscriptionRecord> records = new ArrayList<>();

        String sql =
                "SELECT s.subscription_id, s.student_id, " +
                        "st.student_name, s.plan_name, s.amount, " +
                        "s.start_date, s.end_date, s.payment_status, " +
                        "s.payment_date " +
                        "FROM subscriptions s " +
                        "JOIN students st ON s.student_id = st.student_id " +
                        "ORDER BY s.subscription_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return records;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    SubscriptionRecord record =
                            new SubscriptionRecord();

                    record.subscriptionId =
                            rs.getInt("subscription_id");

                    record.studentId =
                            rs.getInt("student_id");

                    record.studentName =
                            rs.getString("student_name");

                    record.planName =
                            rs.getString("plan_name");

                    record.amount =
                            rs.getDouble("amount");

                    record.startDate =
                            rs.getString("start_date");

                    record.endDate =
                            rs.getString("end_date");

                    record.paymentStatus =
                            rs.getString("payment_status");

                    record.paymentDate =
                            rs.getString("payment_date");

                    records.add(record);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    // REQUEST CLASS
    public static class SubscriptionRequest {
        public int studentId;
        public String planName;
    }

    // RESPONSE CLASS
    public static class SubscriptionRecord {
        public int subscriptionId;
        public int studentId;
        public String studentName;
        public String planName;
        public double amount;
        public String startDate;
        public String endDate;
        public String paymentStatus;
        public String paymentDate;
    }
}
