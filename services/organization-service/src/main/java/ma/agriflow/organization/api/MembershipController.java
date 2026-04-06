package ma.agriflow.organization.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import ma.agriflow.organization.api.dto.MembershipDtos.AcceptInvitationRequest;
import ma.agriflow.organization.api.dto.MembershipDtos.ChangeRolesRequest;
import ma.agriflow.organization.api.dto.MembershipDtos.InvitationResponse;
import ma.agriflow.organization.api.dto.MembershipDtos.InviteRequest;
import ma.agriflow.organization.api.dto.MembershipDtos.MembershipResponse;
import ma.agriflow.organization.api.dto.MembershipDtos.MyMembershipResponse;
import ma.agriflow.organization.application.membership.InvitationUseCases;
import ma.agriflow.organization.application.membership.MembershipUseCases;
import ma.agriflow.organization.domain.membership.Invitation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adhesions et invitations (RG-ORG-01 a RG-ORG-05).
 *
 * <p>Les droits ne sont pas portes par les annotations : chaque cas d'utilisation verifie l'adhesion
 * de l'utilisateur courant a l'organisation visee (ADR-0004).
 */
@RestController
@Tag(name = "Memberships", description = "Adhesions, roles metier et invitations")
@SecurityRequirement(name = "bearer-jwt")
public class MembershipController {

    private final InvitationUseCases invitations;
    private final MembershipUseCases memberships;

    public MembershipController(InvitationUseCases invitations, MembershipUseCases memberships) {
        this.invitations = invitations;
        this.memberships = memberships;
    }

    @PostMapping("/api/v1/organizations/{organizationId}/invitations")
    @Operation(summary = "Inviter un utilisateur (ORG_ADMIN ou PLATFORM_ADMIN)")
    public ResponseEntity<InvitationResponse> invite(
            @PathVariable UUID organizationId, @Valid @RequestBody InviteRequest request) {
        Invitation.Issued issued = invitations.invite(organizationId, request.email(), request.roles());
        return ResponseEntity.created(URI.create("/api/v1/organizations/" + organizationId + "/invitations/"
                        + issued.invitation().id()))
                .body(InvitationResponse.issued(issued));
    }

    @GetMapping("/api/v1/organizations/{organizationId}/invitations")
    @Operation(summary = "Lister les invitations (ORG_ADMIN)")
    public List<InvitationResponse> listInvitations(@PathVariable UUID organizationId) {
        return invitations.list(organizationId).stream()
                .map(InvitationResponse::from)
                .toList();
    }

    @PostMapping("/api/v1/organizations/{organizationId}/invitations/{invitationId}/revoke")
    @Operation(summary = "Revoquer une invitation en attente (ORG_ADMIN)")
    public InvitationResponse revokeInvitation(@PathVariable UUID organizationId, @PathVariable UUID invitationId) {
        return InvitationResponse.from(invitations.revoke(organizationId, invitationId));
    }

    @PostMapping("/api/v1/invitations/accept")
    @Operation(summary = "Accepter une invitation (utilisateur connecte, e-mail identique)")
    public ResponseEntity<MembershipResponse> accept(@Valid @RequestBody AcceptInvitationRequest request) {
        MembershipResponse membership = MembershipResponse.from(invitations.accept(request.token()));
        return ResponseEntity.created(URI.create(
                        "/api/v1/organizations/" + membership.organizationId() + "/memberships/" + membership.id()))
                .body(membership);
    }

    @GetMapping("/api/v1/organizations/{organizationId}/memberships")
    @Operation(summary = "Lister les membres (membre de l'organisation)")
    public List<MembershipResponse> listMembers(@PathVariable UUID organizationId) {
        return memberships.listForOrganization(organizationId).stream()
                .map(MembershipResponse::from)
                .toList();
    }

    @PutMapping("/api/v1/organizations/{organizationId}/memberships/{membershipId}/roles")
    @Operation(summary = "Modifier les roles metier d'un membre (ORG_ADMIN)")
    public MembershipResponse changeRoles(
            @PathVariable UUID organizationId,
            @PathVariable UUID membershipId,
            @Valid @RequestBody ChangeRolesRequest request) {
        return MembershipResponse.from(memberships.changeRoles(organizationId, membershipId, request.roles()));
    }

    @PostMapping("/api/v1/organizations/{organizationId}/memberships/{membershipId}/revoke")
    @Operation(summary = "Revoquer une adhesion (ORG_ADMIN)")
    public MembershipResponse revoke(@PathVariable UUID organizationId, @PathVariable UUID membershipId) {
        return MembershipResponse.from(memberships.revoke(organizationId, membershipId));
    }

    @GetMapping("/api/v1/memberships/me")
    @Operation(summary = "Organisations de l'utilisateur connecte")
    public List<MyMembershipResponse> mine() {
        return memberships.mine().stream().map(MyMembershipResponse::from).toList();
    }
}
