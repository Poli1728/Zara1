package org.zara.Model;

import java.util.regex.Pattern;

public final class FieldValidator {
    private FieldValidator() {}

    private static final int USERNAME_MIN = 3;
    private static final int USERNAME_MAX = 20;

    private static final int PASSWORD_MIN = 6;
    private static final int PASSWORD_MAX = 64;

    private static final int FULLNAME_MIN = 2;
    private static final int FULLNAME_MAX = 60;

    private static final int EMAIL_MAX = 120;


    private static final Pattern USERNAME_RE = Pattern.compile("^[A-Za-z0-9._-]+$");
    private static final Pattern FULLNAME_RE = Pattern.compile("^[\\p{L}][\\p{L} '\\-\\.]*$");
    private static final Pattern EMAIL_RE = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");


    public static ValidationResult validate(FieldType type, String value) {
        String v = value == null ? "" : value.trim();

        return switch (type) {
            case USERNAME -> validateUsername(v);
            case PASSWORD -> validatePassword(v);
            case FULL_NAME -> validateFullName(v);
            case EMAIL -> validateEmail(v);
        };
    }

    private static ValidationResult validateUsername(String v) {
        if (v.isBlank()) return ValidationResult.fail("Inserisci username.");
        if (v.length() < USERNAME_MIN) return ValidationResult.fail("Username troppo corto (min " + USERNAME_MIN + ").");
        if (v.length() > USERNAME_MAX) return ValidationResult.fail("Username troppo lungo (max " + USERNAME_MAX + ").");
        if (!USERNAME_RE.matcher(v).matches())
            return ValidationResult.fail("Username non valido: usa solo lettere, numeri, punto, trattino o underscore.");
        if (v.startsWith(".") || v.endsWith(".") || v.contains(".."))
            return ValidationResult.fail("Username non valido: evita punti iniziali/finali o doppi punti.");
        return ValidationResult.ok(v);
    }

    private static ValidationResult validatePassword(String v) {
        if (v.isBlank()) return ValidationResult.fail("Inserisci password.");
        if (v.length() < PASSWORD_MIN) return ValidationResult.fail("Password troppo corta (min " + PASSWORD_MIN + ").");
        if (v.length() > PASSWORD_MAX) return ValidationResult.fail("Password troppo lunga (max " + PASSWORD_MAX + ").");

        boolean hasLetter = v.chars().anyMatch(Character::isLetter);
        boolean hasDigit  = v.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            return ValidationResult.fail("Password debole: usa almeno 1 lettera e 1 numero.");
        }

        if (v.chars().anyMatch(Character::isWhitespace)) {
            return ValidationResult.fail("Password non valida: niente spazi.");
        }

        return ValidationResult.ok(v);
    }

    private static ValidationResult validateFullName(String v) {
        if (v.isBlank())  return ValidationResult.fail("Inserisci il nome completo.");
        if (v.length() < FULLNAME_MIN) return ValidationResult.fail("Nome troppo corto (min " + FULLNAME_MIN + ").");
        if (v.length() > FULLNAME_MAX) return ValidationResult.fail("Nome troppo lungo (max " + FULLNAME_MAX + ").");
        if (!FULLNAME_RE.matcher(v).matches())
            return ValidationResult.fail("Nome non valido: usa solo lettere e caratteri comuni (spazio, apostrofo, trattino).");
        return ValidationResult.ok(v);
    }

    private static ValidationResult validateEmail(String v) {
        if (v.isBlank()) return ValidationResult.fail("Inserisci l'email.");
        if (v.length() > EMAIL_MAX) return ValidationResult.fail("Email troppo lunga (max " + EMAIL_MAX + ").");
        if (!EMAIL_RE.matcher(v).matches()) return ValidationResult.fail("Email non valida.");
        return ValidationResult.ok(v);
    }



    public record ValidationResult(boolean ok, String value, String message) {
        public static ValidationResult ok(String cleaned) {
            return new ValidationResult(true, cleaned, null);
        }
        public static ValidationResult fail(String msg) {
            return new ValidationResult(false, null, msg);
        }
    }
}