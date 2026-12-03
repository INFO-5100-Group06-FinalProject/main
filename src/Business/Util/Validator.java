package Business.Util;

import java.util.regex.Pattern;

/**
 * Every form check in one place, so all screens apply the same rules.
 * Each method returns true when the value is acceptable.
 */
public class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z '\\-]{0,49}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z][A-Za-z0-9._]{3,19}$");

    public static final String PASSWORD_RULES =
            "Password needs 8+ characters with an uppercase letter, a lowercase letter, a number and a symbol.";
    public static final String USERNAME_RULES =
            "Username must be 4-20 characters, start with a letter, and use only letters, numbers, . or _.";

    private Validator() { }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isStrongPassword(String pw) {
        if (pw == null || pw.length() < 8) return false;
        boolean upper = false, lower = false, digit = false, symbol = false;
        for (char c : pw.toCharArray()) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else if (!Character.isWhitespace(c)) symbol = true;
        }
        return upper && lower && digit && symbol;
    }

    public static boolean isValidUsername(String u) {
        return u != null && USERNAME.matcher(u).matches();
    }

    public static boolean isValidEmail(String e) {
        return e != null && EMAIL.matcher(e.trim()).matches();
    }

    public static boolean isValidName(String n) {
        return n != null && NAME.matcher(n.trim()).matches();
    }

    public static boolean isValidAge(int age) {
        return age >= 0 && age <= 120;
    }
}
