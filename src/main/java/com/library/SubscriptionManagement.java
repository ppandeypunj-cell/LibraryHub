
package com.library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SubscriptionManagement {

    // Add Subscription
    public String addSubscription(int studentId, String planName) {

        int months;
        double amount;

        switch (planName.toUpperCase()) {
            case "1 MONTH":
                months = 1;
                amount = 100;
                break;

            case "3 MONTHS":
                months = 3;
                amount = 250;
                break;

            case "6 MONTHS":
                months = 6;
                amount = 450;
                break;

            case "12 MONTHS":
                months = 12;
                amount = 800;
                break;

            default:
                return "Invalid subscription plan!";
        }

        String studentQuery =
                "SELECT student_id FROM students WHERE student_id = ?";

        String insertQuery =
                "INSERT INTO subscriptions " +
                        "(student_id, plan_name, amount, start_date, end_date, payment_status) " +
                        "SELECT ?, ?, ?, start_date, " +
                        "DATE_ADD(start_date, INTERVAL ? MONTH), 'UNPAID' " +
                        "FROM (" +
                        "SELECT CASE " +
                        "WHEN MAX(end_date) >= CURRENT_DATE " +
                        "THEN DATE_ADD(MAX(end_date), INTERVAL 1 DAY) " +
                        "ELSE CURRENT_DATE END AS start_date " +
                        "FROM subscriptions " +
                        "WHERE student_id = ? AND payment_status = 'PAID'" +
                        ") AS renewal";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed!";
            }

            try (PreparedStatement check =
                         con.prepareStatement(studentQuery)) {

                check.setInt(1, studentId);

                try (ResultSet rs = check.executeQuery()) {

                    if (!rs.next()) {
                        return "Student ID does not exist!";
                    }
                }
            }

            try (PreparedStatement ps =
                         con.prepareStatement(insertQuery)) {

                ps.setInt(1, studentId);
                ps.setString(2, planName);
                ps.setDouble(3, amount);
                ps.setInt(4, months);
                ps.setInt(5, studentId);

                ps.executeUpdate();

                return "Subscription added successfully! Payment pending.";
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return "Error while adding subscription!";
        }
    }

    // View All Subscriptions
    public ResultSet getSubscriptions(Connection con)
            throws SQLException {

        String query =
                "SELECT s.subscription_id, s.student_id, " +
                        "st.student_name, s.plan_name, s.amount, " +
                        "s.start_date, s.end_date, s.payment_status, " +
                        "s.payment_date " +
                        "FROM subscriptions s " +
                        "JOIN students st ON s.student_id = st.student_id " +
                        "ORDER BY s.subscription_id DESC";

        PreparedStatement ps = con.prepareStatement(query);

        return ps.executeQuery();
    }
    // PAY SUBSCRIPTION
    public String paySubscription(int subscriptionId) {

        if (subscriptionId <= 0) {
            return "Invalid Subscription ID!";
        }

        String query =
                "UPDATE subscriptions " +
                        "SET payment_status = 'PAID', " +
                        "payment_date = CURRENT_DATE " +
                        "WHERE subscription_id = ? " +
                        "AND payment_status = 'UNPAID'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return "Database connection failed!";
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, subscriptionId);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    return "Subscription not found or already paid!";
                }

                return "Subscription payment successful!";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error while processing payment!";
        }
    }
}
