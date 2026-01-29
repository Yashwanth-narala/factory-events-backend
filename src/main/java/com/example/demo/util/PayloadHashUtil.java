package com.example.demo.util;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PayloadHashUtil {

    private PayloadHashUtil() {
        // prevent instantiation
    }

    public static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate payload hash", e);
        }
    }
}

