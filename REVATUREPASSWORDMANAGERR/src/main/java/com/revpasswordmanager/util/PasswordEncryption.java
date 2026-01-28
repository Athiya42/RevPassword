package com.revpasswordmanager.util;

import java.util.Base64;

public class PasswordEncryption {

    // Encrypt password
    public static String encrypt(String plainText) {
        return Base64.getEncoder().encodeToString(plainText.getBytes());
    }

    // Decrypt password
    public static String decrypt(String encryptedText) {
        return new String(Base64.getDecoder().decode(encryptedText));
    }
}
