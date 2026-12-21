package com.smartcareer;

/*
 * INPUT VALIDATION - yahan se validation rules change hote hain.
 * Agar email ka format ya password ki strength ki rule badalni ho
 * to sirf isi file me change karein.
 */
public final class Validation {

    // EMAIL FORMAT CHANGE IDR SA (number-only email reject hota hai)
    // Login bhi sirf email se hota hai - name/username se nahi.
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    // STRONG PASSWORD RULE CHANGE IDR SA:
    // kam az kam 8 characters + 1 uppercase + 1 lowercase + 1 digit + 1 special character
    public static final int PASSWORD_MIN_LENGTH = 8;
    private static final String PASSWORD_UPPER = ".*[A-Z].*";
    private static final String PASSWORD_LOWER = ".*[a-z].*";
    private static final String PASSWORD_DIGIT = ".*[0-9].*";
    private static final String PASSWORD_SPECIAL = ".*[^A-Za-z0-9].*";

    // register.html me dikhane wali hint / error message (ek hi jagah se change hoti hai)
    public static final String PASSWORD_RULE_MESSAGE =
            "Password must be at least 8 characters and include an uppercase letter, "
            + "a lowercase letter, a number and a special character.";

    private Validation() {
    }

    public static boolean isValidEmail(String value) {
        return value != null && value.trim().matches(EMAIL_REGEX);
    }

    public static boolean isValidPassword(String value) {
        if (value == null) {
            return false;
        }
        String pass = value.trim();
        return pass.length() >= PASSWORD_MIN_LENGTH
                && pass.matches(PASSWORD_UPPER)
                && pass.matches(PASSWORD_LOWER)
                && pass.matches(PASSWORD_DIGIT)
                && pass.matches(PASSWORD_SPECIAL);
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
