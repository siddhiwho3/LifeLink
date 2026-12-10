package com.lifelink.utilities;

import com.lifelink.exception.ValidationException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Input validation. Every method throws ValidationException with a
 * user-friendly message, so forms can show exactly what is wrong.
 */
public final class Validator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** After normalisation: optional +, then 10–15 digits. */
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,99}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{4,30}$");
    private static final Pattern CITY = Pattern.compile("^[A-Za-z][A-Za-z .-]{1,59}$");

    private Validator() { }

    public static String requireText(String value, String field) throws ValidationException {
        if (StringUtils.isBlank(value)) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }

    public static String validateName(String name, String field) throws ValidationException {
        String n = requireText(name, field);
        if (!NAME.matcher(n).matches()) {
            throw new ValidationException(field + " may contain only letters, spaces, dots, hyphens and apostrophes (2–100 characters).");
        }
        return StringUtils.toTitleCase(n);
    }

    public static String validateEmail(String email) throws ValidationException {
        String e = requireText(email, "E-mail").toLowerCase();
        if (!EMAIL.matcher(e).matches()) {
            throw new ValidationException("Please enter a valid e-mail address (e.g. name@example.com).");
        }
        return e;
    }

    /** Returns the normalised phone number. */
    public static String validatePhone(String phone) throws ValidationException {
        String p = StringUtils.normalizePhone(requireText(phone, "Phone number"));
        if (!PHONE.matcher(p).matches()) {
            throw new ValidationException("Phone number must contain 10–15 digits (an optional leading + is allowed).");
        }
        return p;
    }

    public static String validateUsername(String username) throws ValidationException {
        String u = requireText(username, "Username");
        if (!USERNAME.matcher(u).matches()) {
            throw new ValidationException("Username must be 4–30 characters: letters, digits, '_' or '.'.");
        }
        return u.toLowerCase();
    }

    public static String validateCity(String city) throws ValidationException {
        String c = requireText(city, "City");
        if (!CITY.matcher(c).matches()) {
            throw new ValidationException("Please enter a valid city name.");
        }
        return StringUtils.toTitleCase(c);
    }

    public static void validatePassword(String password, String confirm) throws ValidationException {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long.");
        }
        boolean hasLetter = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) {
            throw new ValidationException("Password must contain at least one letter and one digit.");
        }
        if (confirm != null && !password.equals(confirm)) {
            throw new ValidationException("Passwords do not match.");
        }
    }

    public static int parsePositiveInt(String text, String field, int min, int max) throws ValidationException {
        String t = requireText(text, field);
        try {
            int v = Integer.parseInt(t);
            if (v < min || v > max) {
                throw new ValidationException(field + " must be between " + min + " and " + max + ".");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }

    public static void requireNotFuture(LocalDate date, String field) throws ValidationException {
        if (date == null) throw new ValidationException(field + " is required.");
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException(field + " cannot be in the future.");
        }
    }

    public static void requireNotPast(LocalDate date, String field) throws ValidationException {
        if (date == null) throw new ValidationException(field + " is required.");
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException(field + " cannot be in the past.");
        }
    }

    public static void requireDateOrder(LocalDate earlier, LocalDate later, String earlierName, String laterName)
            throws ValidationException {
        if (earlier == null || later == null) {
            throw new ValidationException(earlierName + " and " + laterName + " are required.");
        }
        if (!later.isAfter(earlier)) {
            throw new ValidationException(laterName + " must be after " + earlierName + ".");
        }
    }

    public static void requireSelection(Object value, String field) throws ValidationException {
        if (value == null) {
            throw new ValidationException("Please select " + field + ".");
        }
    }
}
