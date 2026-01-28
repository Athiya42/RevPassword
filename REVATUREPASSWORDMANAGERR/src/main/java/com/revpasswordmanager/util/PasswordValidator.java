package com.revpasswordmanager.util;

import java.util.regex.Pattern;

public class PasswordValidator {

    private static final String PASSWORD_REGEX =
            "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$";

    public static boolean isValidPassword(String password) {
        return Pattern.matches(PASSWORD_REGEX, password);
    }

    public static String getPasswordRules() {
        return """
                Password must contain:
                - At least 8 characters
                - At least 1 uppercase letter
                - At least 1 lowercase letter
                - At least 1 number
                - At least 1 special character (@ # $ % ^ & + = !)
                """;
    }
}
