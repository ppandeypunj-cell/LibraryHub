


package com.library;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/api/razorpay")
@CrossOrigin
public class RazorpayController {

    private final RazorpayService razorpayService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${razorpay.key.id}")
    private String keyId;

    public RazorpayController(RazorpayService razorpayService) {
        this.razorpayService = razorpayService;
    }

    @PostMapping("/create-order/{subscriptionId}")
    public Map<String, Object> createOrder(
            @PathVariable int subscriptionId) {

        Map<String, Object> result = new HashMap<>();

        if (subscriptionId <= 0) {
            result.put("error", "Invalid Subscription ID!");
            return result;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection failed!");
            }

            String query =
                    "SELECT amount, payment_status FROM subscriptions " +
                            "WHERE subscription_id = ?";

            BigDecimal amount;

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, subscriptionId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new RuntimeException("Subscription not found!");
                    }

                    if (!"UNPAID".equals(rs.getString("payment_status"))) {
                        throw new RuntimeException("Subscription is already paid!");
                    }

                    amount = rs.getBigDecimal("amount");
                }
            }

            int amountInPaise = amount
                    .multiply(new BigDecimal("100"))
                    .intValueExact();

            String response = razorpayService.createOrder(amountInPaise);

            JsonNode orderJson = objectMapper.readTree(response);
            String orderId = orderJson.get("id").asText();

            String updateQuery =
                    "UPDATE subscriptions SET razorpay_order_id = ? " +
                            "WHERE subscription_id = ? AND payment_status = 'UNPAID'";

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                ps.setString(1, orderId);
                ps.setInt(2, subscriptionId);
                ps.executeUpdate();
            }

            result.put("keyId", keyId);
            result.put("orderId", orderId);
            result.put("amount", amountInPaise);
            result.put("currency", "INR");

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", e.getMessage());
            return result;
        }
    }
    // CREATE RAZORPAY ORDER FOR FINE PAYMENT
    @PostMapping("/create-fine-order/{recordId}")
    public Map<String, Object> createFineOrder(
            @PathVariable int recordId) {

        Map<String, Object> result = new HashMap<>();

        if (recordId <= 0) {
            result.put("error", "Invalid Record ID!");
            return result;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection failed!");
            }

            String query =
                    "SELECT fine_amount, fine_status, return_date " +
                            "FROM issue_records WHERE record_id = ?";

            BigDecimal amount;

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, recordId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new RuntimeException("Issue record not found!");
                    }

                    if (rs.getDate("return_date") == null) {
                        throw new RuntimeException(
                                "Return the book before paying its fine!");
                    }

                    if (!"PENDING".equals(rs.getString("fine_status"))) {
                        throw new RuntimeException("No pending fine found!");
                    }

                    amount = rs.getBigDecimal("fine_amount");
                }
            }

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Invalid fine amount!");
            }

            int amountInPaise = amount
                    .multiply(new BigDecimal("100"))
                    .intValueExact();

            String response = razorpayService.createOrder(amountInPaise);

            JsonNode orderJson = objectMapper.readTree(response);
            String orderId = orderJson.get("id").asText();

            String updateQuery =
                    "UPDATE issue_records SET razorpay_order_id = ? " +
                            "WHERE record_id = ? AND fine_status = 'PENDING'";

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                ps.setString(1, orderId);
                ps.setInt(2, recordId);
                ps.executeUpdate();
            }

            result.put("keyId", keyId);
            result.put("orderId", orderId);
            result.put("amount", amountInPaise);
            result.put("currency", "INR");

        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", e.getMessage());
        }

        return result;
    }

    // VERIFY FINE PAYMENT
    @PostMapping("/verify-fine-payment")
    public Map<String, Object> verifyFinePayment(
            @RequestBody FinePaymentRequest request) {

        Map<String, Object> result = new HashMap<>();

        if (request == null || request.recordId <= 0
                || request.orderId == null
                || request.paymentId == null
                || request.signature == null) {

            result.put("success", false);
            result.put("message", "Invalid payment details!");
            return result;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection failed!");
            }

            con.setAutoCommit(false);

            try {
                String query =
                        "SELECT fine_amount, fine_status, razorpay_order_id " +
                                "FROM issue_records WHERE record_id = ? FOR UPDATE";

                BigDecimal amount;

                try (PreparedStatement ps = con.prepareStatement(query)) {

                    ps.setInt(1, request.recordId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new RuntimeException("Issue record not found!");
                        }

                        if (!"PENDING".equals(rs.getString("fine_status"))) {
                            throw new RuntimeException("Fine is already paid or not pending!");
                        }

                        String savedOrderId = rs.getString("razorpay_order_id");

                        if (savedOrderId == null ||
                                !savedOrderId.equals(request.orderId)) {
                            throw new RuntimeException("Order ID mismatch!");
                        }

                        amount = rs.getBigDecimal("fine_amount");
                    }
                }

                boolean verified = razorpayService.verifySignature(
                        request.orderId,
                        request.paymentId,
                        request.signature
                );
                if (!verified) {
                    throw new RuntimeException("Payment verification failed!");
                }

                JsonNode paymentDetails =
                        razorpayService.fetchPaymentDetails(request.paymentId);

                if (!"captured".equals(paymentDetails.path("status").asText())) {
                    throw new RuntimeException("Payment is not captured!");
                }

                if (!request.orderId.equals(paymentDetails.path("order_id").asText())) {
                    throw new RuntimeException("Payment order mismatch!");
                }

                if (!"INR".equals(paymentDetails.path("currency").asText())) {
                    throw new RuntimeException("Invalid payment currency!");
                }

                if (paymentDetails.path("amount").asInt() !=
                        amount.multiply(new BigDecimal("100")).intValueExact()) {
                    throw new RuntimeException("Payment amount mismatch!");
                }
                String subscriptionDuplicateCheck =
                        "SELECT payment_id FROM fine_payments " +
                                "WHERE razorpay_payment_id = ?";

                try (PreparedStatement ps = con.prepareStatement(subscriptionDuplicateCheck)) {
                    ps.setString(1, request.paymentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new RuntimeException("This payment has already been processed!");
                        }
                    }
                }

                String insertQuery =
                        "INSERT INTO fine_payments " +
                                "(record_id, amount, payment_method, " +
                                "razorpay_order_id, razorpay_payment_id) " +
                                "VALUES (?, ?, 'RAZORPAY', ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(insertQuery)) {
                    ps.setInt(1, request.recordId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, request.orderId);
                    ps.setString(4, request.paymentId);
                    ps.executeUpdate();
                }
                String duplicateCheck =
                        "SELECT payment_id FROM subscriptions " +
                                "WHERE razorpay_payment_id = ?";

                try (PreparedStatement ps = con.prepareStatement(duplicateCheck)) {

                    ps.setString(1, request.paymentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new RuntimeException(
                                    "This payment has already been processed!"
                            );
                        }
                    }
                }
                String updateQuery =
                        "UPDATE issue_records SET fine_status = 'PAID' " +
                                "WHERE record_id = ? AND fine_status = 'PENDING'";

                try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                    ps.setInt(1, request.recordId);

                    if (ps.executeUpdate() != 1) {
                        throw new RuntimeException("Fine status update failed!");
                    }
                }

                con.commit();

                result.put("success", true);
                result.put("message", "Fine payment successful!");

            } catch (Exception e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }
    @GetMapping("/fine-payments")
    public List<Map<String, Object>> getFinePayments() {

        List<Map<String, Object>> payments = new ArrayList<>();

        String query = "SELECT payment_id, record_id, amount, payment_date, " +
                "payment_method, razorpay_order_id, razorpay_payment_id " +
                "FROM fine_payments ORDER BY payment_date DESC, payment_id DESC";
        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            return payments;
        }
        try (Connection con = connection;
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> payment = new HashMap<>();

                payment.put("paymentId", rs.getInt("payment_id"));
                payment.put("recordId", rs.getInt("record_id"));
                payment.put("amount", rs.getBigDecimal("amount"));
                payment.put("paymentDate", rs.getTimestamp("payment_date"));
                payment.put("paymentMethod", rs.getString("payment_method"));
                payment.put("razorpayOrderId", rs.getString("razorpay_order_id"));
                payment.put("razorpayPaymentId", rs.getString("razorpay_payment_id"));

                payments.add(payment);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return payments;

    }

    // SUBSCRIPTION PAYMENT HISTORY
    @GetMapping("/subscription-payments")
    public List<Map<String, Object>> getSubscriptionPayments() {

        List<Map<String, Object>> payments = new ArrayList<>();

        String query =
                "SELECT subscription_id, student_id, plan_name, amount, " +
                        "start_date, end_date, payment_status, payment_date, " +
                        "razorpay_order_id, razorpay_payment_id " +
                        "FROM subscriptions " +
                        "WHERE payment_status = 'PAID' " +
                        "ORDER BY payment_date DESC, subscription_id DESC";

        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            System.out.println("Subscription payments: Database unavailable.");
            return payments;
        }

        try (Connection con = connection;
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> payment = new HashMap<>();

                payment.put("subscriptionId", rs.getInt("subscription_id"));
                payment.put("studentId", rs.getInt("student_id"));
                payment.put("planName", rs.getString("plan_name"));
                payment.put("amount", rs.getBigDecimal("amount"));
                payment.put("startDate", rs.getDate("start_date"));
                payment.put("endDate", rs.getDate("end_date"));
                payment.put("paymentStatus", rs.getString("payment_status"));
                payment.put("paymentDate", rs.getDate("payment_date"));
                payment.put("razorpayOrderId", rs.getString("razorpay_order_id"));
                payment.put("razorpayPaymentId", rs.getString("razorpay_payment_id"));

                payments.add(payment);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return payments;
    }

    // FINE PAYMENT REQUEST
    public static class FinePaymentRequest {
        public int recordId;
        public String orderId;
        public String paymentId;
        public String signature;
    }



    @PostMapping("/verify-payment")
    public Map<String, Object> verifyPayment(
            @RequestBody PaymentRequest request) {

        Map<String, Object> result = new HashMap<>();

        if (request == null || request.subscriptionId <= 0
                || request.orderId == null
                || request.paymentId == null
                || request.signature == null) {

            result.put("success", false);
            result.put("message", "Invalid payment details!");
            return result;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new RuntimeException("Database connection failed!");
            }

            con.setAutoCommit(false);

            try {
                BigDecimal amount;
                String query =
                        "SELECT razorpay_order_id, payment_status, amount " +
                                "FROM subscriptions WHERE subscription_id = ? FOR UPDATE";
                try (PreparedStatement ps = con.prepareStatement(query)) {
                    ps.setInt(1, request.subscriptionId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RuntimeException("Subscription not found!");
                        }

                        if (!"UNPAID".equals(rs.getString("payment_status"))) {
                            throw new RuntimeException("Subscription already paid!");
                        }
                        amount = rs.getBigDecimal("amount");

                        String savedOrderId = rs.getString("razorpay_order_id");

                        if (savedOrderId == null ||
                                !savedOrderId.equals(request.orderId)) {
                            throw new RuntimeException("Order ID mismatch!");
                        }
                    }
                }

                boolean verified = razorpayService.verifySignature(
                        request.orderId,
                        request.paymentId,
                        request.signature
                );

                if (!verified) {
                    throw new RuntimeException("Payment signature verification failed!");
                }
                JsonNode paymentDetails =
                        razorpayService.fetchPaymentDetails(request.paymentId);

                if (!"captured".equals(paymentDetails.path("status").asText())) {
                    throw new RuntimeException("Payment is not captured!");
                }

                if (!request.orderId.equals(paymentDetails.path("order_id").asText())) {
                    throw new RuntimeException("Payment order mismatch!");
                }

                if (!"INR".equals(paymentDetails.path("currency").asText())) {
                    throw new RuntimeException("Invalid payment currency!");
                }

                if (paymentDetails.path("amount").asInt() !=
                        amount.multiply(new BigDecimal("100")).intValueExact()) {
                    throw new RuntimeException("Payment amount mismatch!");
                }

                String updateQuery =
                        "UPDATE subscriptions SET payment_status = 'PAID', " +
                                "payment_date = CURRENT_DATE, razorpay_payment_id = ? " +
                                "WHERE subscription_id = ? AND razorpay_order_id = ? " +
                                "AND payment_status = 'UNPAID'";

                try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                    ps.setString(1, request.paymentId);
                    ps.setInt(2, request.subscriptionId);
                    ps.setString(3, request.orderId);

                    if (ps.executeUpdate() != 1) {
                        throw new RuntimeException("Payment status update failed!");
                    }
                }

                con.commit();

                result.put("success", true);
                result.put("message", "Payment verified successfully!");

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }

    public static class PaymentRequest {
        public int subscriptionId;
        public String orderId;
        public String paymentId;
        public String signature;


    }
    // DASHBOARD FINANCIAL STATISTICS
    @GetMapping("/dashboard-stats")
    public Map<String, Object> getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();
        Connection connection = DBConnection.getConnection();

        if (connection == null) {
            stats.put("error", "Database connection failed");
            return stats;
        }

        String query =
                "SELECT " +
                        "COALESCE((SELECT SUM(fine_amount) FROM issue_records " +
                        "WHERE fine_status = 'PENDING'), 0) AS pendingFine, " +

                        "COALESCE((SELECT SUM(amount) FROM fine_payments), 0) " +
                        "AS fineCollected, " +

                        "(SELECT COUNT(*) FROM subscriptions " +
                        "WHERE payment_status = 'PAID' " +
                        "AND end_date >= CURRENT_DATE) AS activeSubscriptions, " +

                        "COALESCE((SELECT SUM(amount) FROM subscriptions " +
                        "WHERE payment_status = 'PAID'), 0) AS subscriptionRevenue";

        try (Connection con = connection;
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                stats.put("pendingFine", rs.getBigDecimal("pendingFine"));
                stats.put("fineCollected", rs.getBigDecimal("fineCollected"));
                stats.put("activeSubscriptions",
                        rs.getInt("activeSubscriptions"));
                stats.put("subscriptionRevenue",
                        rs.getBigDecimal("subscriptionRevenue"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            stats.put("error", "Unable to load dashboard statistics");
        }

        return stats;
    }
    // RECENT PAYMENTS
    @GetMapping("/recent-payments")
    public List<Map<String, Object>> getRecentPayments() {

        List<Map<String, Object>> payments = new ArrayList<>();
        Connection connection = DBConnection.getConnection();
        if (connection == null) {
            throw new RuntimeException("Database connection failed. Please check DB configuration.");
        }

        String query =
                "SELECT * FROM (" +

                        "SELECT " +
                        "fp.payment_id AS paymentId, " +
                        "ir.student_id AS studentId, " +
                        "'Fine' AS paymentType, " +
                        "fp.amount AS amount, " +
                        "fp.payment_date AS paymentDate, " +
                        "'PAID' AS paymentStatus " +
                        "FROM fine_payments fp " +
                        "JOIN issue_records ir ON fp.record_id = ir.record_id " +

                        "UNION ALL " +

                        "SELECT " +
                        "s.subscription_id AS paymentId, " +
                        "s.student_id AS studentId, " +
                        "'Subscription' AS paymentType, " +
                        "s.amount AS amount, " +
                        "s.payment_date AS paymentDate, " +
                        "s.payment_status AS paymentStatus " +
                        "FROM subscriptions s " +
                        "WHERE s.payment_status = 'PAID' " +

                        ") AS recentPayments " +
                        "ORDER BY paymentDate DESC, paymentId DESC " +
                        "LIMIT 10";

        try (Connection con = connection;
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> payment = new HashMap<>();

                payment.put("paymentId", rs.getInt("paymentId"));
                payment.put("studentId", rs.getInt("studentId"));
                payment.put("paymentType", rs.getString("paymentType"));
                payment.put("amount", rs.getBigDecimal("amount"));
                payment.put("paymentDate", rs.getTimestamp("paymentDate"));
                payment.put("paymentStatus", rs.getString("paymentStatus"));

                payments.add(payment);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return payments;
    }
}