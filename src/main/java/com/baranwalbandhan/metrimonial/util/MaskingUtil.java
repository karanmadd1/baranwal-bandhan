package com.baranwalbandhan.metrimonial.util;

public class MaskingUtil {

    // rahul@example.com → r***@example.com
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@");
        String local = parts[0];
        String masked = local.charAt(0) + "***";
        return masked + "@" + parts[1];
    }

    // 9876543210 → 98*****210
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return "***";
        return phone.substring(0, 2) + "*****" + phone.substring(phone.length() - 3);
    }
}
