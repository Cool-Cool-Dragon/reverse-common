package com.reverse.common.util;

import com.reverse.common.annotation.FieldProcessor;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CryptoUtil {
    public static String encryptNumber(Number number, FieldProcessor.CryptoAlgorithm algorithm, String secretKey) {
        if (number == null) return null;
        return encrypt(number.toString(), algorithm, secretKey);
    }

    public static Number decryptNumber(String encrypted, FieldProcessor.CryptoAlgorithm algorithm, Class<?> targetType, String secretKey) {
        String decrypted = decrypt(encrypted, algorithm, secretKey);
        if (decrypted == null) return null;

        try {
            if (targetType == Long.class || targetType == long.class) {
                return Long.parseLong(decrypted);
            } else if (targetType == Integer.class || targetType == int.class) {
                return Integer.parseInt(decrypted);
            } else if (targetType == Double.class || targetType == double.class) {
                return Double.parseDouble(decrypted);
            } else if (targetType == Float.class || targetType == float.class) {
                return Float.parseFloat(decrypted);
            }
        } catch (NumberFormatException e) {
            throw new RuntimeException("Failed to decrypt number", e);
        }

        throw new UnsupportedOperationException("Unsupported number type: " + targetType.getName());
    }

    public static String encrypt(String input, FieldProcessor.CryptoAlgorithm algorithm, String secretKey) {
        if (input == null) return null;

        try {
            switch (algorithm) {
                case AES:
                    return encryptAES(input, secretKey);
                case BASE64:
                    return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
                default:
                    return input;
            }
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public static String decrypt(String input, FieldProcessor.CryptoAlgorithm algorithm, String secretKey) {
        if (input == null) return null;

        try {
            switch (algorithm) {
                case AES:
                    return decryptAES(input, secretKey);
                case BASE64:
                    return new String(Base64.getDecoder().decode(input), StandardCharsets.UTF_8);
                default:
                    return input;
            }
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

    private static String encryptAES(String input, String key) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(input.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    private static String decryptAES(String input, String key) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedBytes = Base64.getDecoder().decode(input);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
