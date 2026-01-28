package com.revpasswordmanager.util;

import java.time.LocalDateTime;
import java.util.Random;

public class OTPGenerator {

    private static String currentOTP;
    private static LocalDateTime expiryTime;

    public static String generateOTP() {

        Random r = new Random();
        int otp = 100000 + r.nextInt(900000); // 6-digit

        currentOTP = String.valueOf(otp);
        expiryTime = LocalDateTime.now().plusMinutes(5);

        return currentOTP;
    }

    public static boolean verifyOTP(String enteredOTP) {

        if (currentOTP == null) return false;

        if (LocalDateTime.now().isAfter(expiryTime)) {
            currentOTP = null; // expired
            return false;
        }

        boolean valid = currentOTP.equals(enteredOTP);
        currentOTP = null; // single use
        return valid;
    }
}
