package com.example.amlak;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class AccessKeyManager {

    private static final String SECRET =
            "Amlak-Private-Activation-Key-2026-ChangeMe";

    private static final String CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    private AccessKeyManager() {}

    public static String signPhone(String phone) {
        try {
            if (phone == null || phone.trim().isEmpty()) {
                return null;
            }

            String number = phone.trim();

            // دو کاراکتر تصادفی برای امکان صدور کد جدید
            String nonce = randomChars(2);

            // امضای اختصاصی شماره و nonce
            String message = number + "|" + nonce;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    SECRET.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");

            mac.init(key);

            byte[] hash = mac.doFinal(
                    message.getBytes(StandardCharsets.UTF_8));

            String encoded = Base64.encodeToString(
                    hash, Base64.NO_WRAP | Base64.NO_PADDING |
                    Base64.URL_SAFE);

            String tag = encodeHash(hash);

            return nonce + tag;

        } catch (Exception e) {
            return null;
        }
    }

    public static boolean verifyPhone(
            String phone, String code, String ignored) {

        try {
            if (phone == null || code == null) return false;

            String number = phone.trim();
            String value = code.trim().toUpperCase();

            if (value.length() != 8) return false;

            String nonce = value.substring(0, 2);
            String expected = createTag(number, nonce);

            return expected != null &&
                    expected.equals(value.substring(2));

        } catch (Exception e) {
            return false;
        }
    }

    private static String createTag(String phone, String nonce) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(
                    SECRET.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"));

            byte[] hash = mac.doFinal(
                    (phone + "|" + nonce)
                            .getBytes(StandardCharsets.UTF_8));

            return encodeHash(hash);

        } catch (Exception e) {
            return null;
        }
    }

    private static String encodeHash(byte[] hash) {

        StringBuilder result = new StringBuilder();

        int buffer = 0;
        int bits = 0;

        for (byte b : hash) {
            buffer = (buffer << 8) | (b & 255);
            bits += 8;

            while (bits >= 5 && result.length() < 6) {
                bits -= 5;
                int index = (buffer >> bits) & 31;
                result.append(CHARS.charAt(index));
            }

            if (result.length() == 6) break;
        }

        return result.toString();
    }

    private static String randomChars(int count) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < count; i++) {
            result.append(CHARS.charAt(
                    RANDOM.nextInt(CHARS.length())));
        }

        return result.toString();
    }
}
