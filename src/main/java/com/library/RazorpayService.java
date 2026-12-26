
package com.library;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class RazorpayService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    public String createOrder(int amountInPaise) throws Exception {
        if (amountInPaise <= 0) {
            throw new IllegalArgumentException("Invalid payment amount!");
        }

        String credentials = keyId + ":" + keySecret;

        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        String requestBody = """
                {
                    "amount": %d,
                    "currency": "INR",
                    "receipt": "library_subscription"
                }
                """.formatted(amountInPaise);

        HttpRequest request = HttpRequest.newBuilder()
                .timeout(java.time.Duration.ofSeconds(20))
                .uri(URI.create("https://api.razorpay.com/v1/orders"))
                .header("Authorization", "Basic " + encodedCredentials)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200
                && response.statusCode() != 201) {
            throw new RuntimeException("Razorpay order creation failed.");
        }

        return response.body();
    }

    public boolean verifySignature(
            String orderId,
            String paymentId,
            String signature) {

        try {
            String data = orderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            String expectedSignature = HexFormat.of().formatHex(hash);

            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public JsonNode fetchPaymentDetails(String paymentId) throws Exception {

        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Invalid payment ID!");
        }

        String credentials = keyId + ":" + keySecret;

        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.razorpay.com/v1/payments/" + paymentId))
                .timeout(java.time.Duration.ofSeconds(20))
                .header("Authorization", "Basic " + encodedCredentials)
                .GET()
                .build();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException("Unable to verify Razorpay payment.");
        }

        return new ObjectMapper().readTree(response.body());
    }
}
