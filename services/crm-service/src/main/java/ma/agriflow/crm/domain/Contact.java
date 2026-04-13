package ma.agriflow.crm.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/** Normalisation et validation des coordonnees. */
public final class Contact {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 .()-]{6,30}$");

    private Contact() {}

    public static String requiredText(String value, String label, int max) {
        String text = optionalText(value, label, max);
        if (text == null) {
            throw new CrmRuleViolationException(label + " est obligatoire.");
        }
        return text;
    }

    public static String optionalText(String value, String label, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.strip();
        if (text.length() > max) {
            throw new CrmRuleViolationException(label + " depasse " + max + " caracteres.");
        }
        return text;
    }

    public static String email(String value) {
        String email = optionalText(value, "L'e-mail", 254);
        if (email != null && !EMAIL.matcher(email).matches()) {
            throw new CrmRuleViolationException("Adresse e-mail invalide.");
        }
        return email == null ? null : email.toLowerCase(Locale.ROOT);
    }

    public static String phone(String value) {
        String phone = optionalText(value, "Le telephone", 30);
        if (phone != null && !PHONE.matcher(phone).matches()) {
            throw new CrmRuleViolationException("Numero de telephone invalide.");
        }
        return phone;
    }
}
