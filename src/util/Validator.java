package util;

import java.time.LocalDate;

/**
 *
 * @author Mostafa
 */
public class Validator {
    public static boolean isNotBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        if (!isNotBlank(name) || name.trim().length() < 2) {
            return false;
        }
        for (char c : name.toCharArray()) {
            if (!Character.isLetter(c) && c != ' ') {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String digits = phone.replace(" ", "").replace("-", "");
        if (digits.length() != 11 || !digits.startsWith("01")) {
            return false;
        }
        for (char c : digits.toCharArray()) {
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidBirthDate(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

    public static boolean isPositive(double number) {
        return number > 0;
    }
}
