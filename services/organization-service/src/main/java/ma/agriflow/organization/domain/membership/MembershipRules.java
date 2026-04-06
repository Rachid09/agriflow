package ma.agriflow.organization.domain.membership;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Validations partagees par Membership et Invitation. */
final class MembershipRules {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private MembershipRules() {}

    static Set<MembershipRole> requireRoles(Set<MembershipRole> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new MembershipRuleViolationException("Au moins un role metier est obligatoire.");
        }
        return Set.copyOf(EnumSet.copyOf(roles));
    }

    static String normalizeEmail(String email) {
        if (email == null
                || !EMAIL.matcher(email.strip()).matches()
                || email.strip().length() > 254) {
            throw new MembershipRuleViolationException("Adresse e-mail invalide.");
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
