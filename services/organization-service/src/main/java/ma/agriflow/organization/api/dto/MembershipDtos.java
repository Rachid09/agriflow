package ma.agriflow.organization.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import ma.agriflow.organization.application.membership.MembershipUseCases.MyMembership;
import ma.agriflow.organization.domain.membership.Invitation;
import ma.agriflow.organization.domain.membership.InvitationStatus;
import ma.agriflow.organization.domain.membership.Membership;
import ma.agriflow.organization.domain.membership.MembershipRole;
import ma.agriflow.organization.domain.membership.MembershipStatus;

/** Contrats HTTP des adhesions et invitations. */
public final class MembershipDtos {

    private MembershipDtos() {}

    @Schema(description = "Invitation d'un utilisateur")
    public record InviteRequest(
            @NotBlank @Email @Size(max = 254) @Schema(example = "fatima@coop-atlas.ma") String email,
            @NotEmpty @Schema(example = "[\"FARM_MANAGER\"]") Set<MembershipRole> roles) {}

    @Schema(description = "Acceptation d'une invitation par l'utilisateur connecte")
    public record AcceptInvitationRequest(@NotBlank @Size(max = 100) String token) {}

    @Schema(description = "Nouveaux roles metier d'un membre")
    public record ChangeRolesRequest(@NotEmpty Set<MembershipRole> roles) {}

    public record InvitationResponse(
            UUID id,
            UUID organizationId,
            String email,
            Set<MembershipRole> roles,
            InvitationStatus status,
            Instant createdAt,
            Instant expiresAt,
            @Schema(description = "Jeton d'acceptation. Renvoye UNE SEULE FOIS, a l'emission.") String token) {

        public static InvitationResponse from(Invitation invitation) {
            return of(invitation, null);
        }

        public static InvitationResponse issued(Invitation.Issued issued) {
            return of(issued.invitation(), issued.rawToken());
        }

        private static InvitationResponse of(Invitation i, String token) {
            return new InvitationResponse(
                    i.id(), i.organizationId(), i.email(), i.roles(), i.status(), i.createdAt(), i.expiresAt(), token);
        }
    }

    public record MembershipResponse(
            UUID id,
            UUID organizationId,
            String userId,
            String email,
            Set<MembershipRole> roles,
            MembershipStatus status,
            Instant createdAt) {

        public static MembershipResponse from(Membership m) {
            return new MembershipResponse(
                    m.id(), m.organizationId(), m.userId(), m.email(), m.roles(), m.status(), m.createdAt());
        }
    }

    @Schema(description = "Organisation de l'utilisateur connecte, pour le selecteur d'organisation")
    public record MyMembershipResponse(
            UUID membershipId,
            UUID organizationId,
            String organizationCode,
            String organizationName,
            String organizationStatus,
            Set<MembershipRole> roles) {

        public static MyMembershipResponse from(MyMembership mine) {
            return new MyMembershipResponse(
                    mine.membership().id(),
                    mine.organization().id(),
                    mine.organization().code().value(),
                    mine.organization().name().value(),
                    mine.organization().status().name(),
                    mine.membership().roles());
        }
    }
}
