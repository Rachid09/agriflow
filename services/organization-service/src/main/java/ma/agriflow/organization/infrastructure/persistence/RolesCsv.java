package ma.agriflow.organization.infrastructure.persistence;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import ma.agriflow.organization.domain.membership.MembershipRole;

/** Conversion des roles metier vers la colonne CSV, dans un ordre stable. */
final class RolesCsv {

    private RolesCsv() {}

    static String write(Set<MembershipRole> roles) {
        return EnumSet.copyOf(roles).stream().map(Enum::name).collect(Collectors.joining(","));
    }

    static Set<MembershipRole> read(String csv) {
        return Arrays.stream(csv.split(","))
                .map(MembershipRole::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(MembershipRole.class)));
    }
}
