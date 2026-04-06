package ma.agriflow.organization.api;

import java.util.List;
import ma.agriflow.organization.application.exception.OrganizationNotFoundException;
import ma.agriflow.organization.application.exception.OrganizationSuspendedException;
import ma.agriflow.organization.application.exception.ResourceNotFoundException;
import ma.agriflow.organization.application.security.OrganizationAccessDeniedException;
import ma.agriflow.organization.domain.InvalidOrganizationCodeException;
import ma.agriflow.organization.domain.InvalidOrganizationNameException;
import ma.agriflow.organization.domain.InvalidStatusTransitionException;
import ma.agriflow.organization.domain.OrganizationCodeAlreadyUsedException;
import ma.agriflow.organization.domain.membership.MembershipRuleViolationException;
import ma.agriflow.organization.technical.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduction des erreurs metier et de validation en reponses RFC 7807.
 *
 * <p>Ce gestionnaire ne traite que des exceptions CONNUES. Les erreurs inattendues restent prises en
 * charge par {@link ma.agriflow.organization.technical.TechnicalExceptionHandler}, afin qu'un defaut
 * reel ne soit jamais masque derriere une erreur metier trompeuse.
 *
 * <p>Il est prioritaire sur le gestionnaire technique, dont le {@code @ExceptionHandler(Exception)}
 * capturerait sinon ces exceptions.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OrganizationExceptionHandler {

    /** Detail d'un champ invalide, expose dans la liste {@code errors} d'une reponse 400. */
    public record FieldError(String field, String message) {}

    /** Code deja utilise (RG-ORG-07) : conflit avec l'etat courant de la ressource. */
    @ExceptionHandler(OrganizationCodeAlreadyUsedException.class)
    ProblemDetail handleCodeAlreadyUsed(OrganizationCodeAlreadyUsedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        problem.setTitle("Code d'organisation deja utilise");
        problem.setType(ProblemType.ORGANIZATION_CODE_ALREADY_USED);
        problem.setProperty("errorCode", ErrorCode.ORGANIZATION_CODE_ALREADY_USED);
        addCorrelationId(problem);
        return problem;
    }

    @ExceptionHandler(OrganizationNotFoundException.class)
    ProblemDetail handleNotFound(OrganizationNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Organisation introuvable");
        problem.setType(ProblemType.ORGANIZATION_NOT_FOUND);
        problem.setProperty("errorCode", ErrorCode.ORGANIZATION_NOT_FOUND);
        addCorrelationId(problem);
        return problem;
    }

    /**
     * Violations detectees par les annotations de validation sur le DTO.
     *
     * <p>Tous les champs fautifs sont rapportes en une seule reponse, plutot que de contraindre le
     * client a corriger une erreur a la fois.
     */
    @ExceptionHandler(InvalidStatusTransitionException.class)
    ProblemDetail handleTransition(InvalidStatusTransitionException exception) {
        return problem(
                HttpStatus.CONFLICT,
                "Transition de statut interdite",
                exception,
                ProblemType.INVALID_STATUS_TRANSITION,
                ErrorCode.INVALID_STATUS_TRANSITION);
    }

    @ExceptionHandler(OrganizationSuspendedException.class)
    ProblemDetail handleSuspended(OrganizationSuspendedException exception) {
        return problem(
                HttpStatus.CONFLICT,
                "Organisation suspendue",
                exception,
                ProblemType.ORGANIZATION_SUSPENDED,
                ErrorCode.ORGANIZATION_SUSPENDED);
    }

    @ExceptionHandler(OrganizationAccessDeniedException.class)
    ProblemDetail handleAccessDenied(OrganizationAccessDeniedException exception) {
        return problem(
                HttpStatus.FORBIDDEN,
                "Acces refuse",
                exception,
                ProblemType.ORGANIZATION_ACCESS_DENIED,
                ErrorCode.ORGANIZATION_ACCESS_DENIED);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleResourceNotFound(ResourceNotFoundException exception) {
        return problem(
                HttpStatus.NOT_FOUND,
                "Ressource introuvable",
                exception,
                ProblemType.RESOURCE_NOT_FOUND,
                ErrorCode.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(MembershipRuleViolationException.class)
    ProblemDetail handleMembershipRule(MembershipRuleViolationException exception) {
        return problem(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Regle metier non respectee",
                exception,
                ProblemType.MEMBERSHIP_RULE_VIOLATION,
                ErrorCode.MEMBERSHIP_RULE_VIOLATION);
    }

    private ProblemDetail problem(
            HttpStatus status, String title, RuntimeException exception, java.net.URI type, String errorCode) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setTitle(title);
        problem.setType(type);
        problem.setProperty("errorCode", errorCode);
        addCorrelationId(problem);
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        List<FieldError> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                .toList();

        ProblemDetail problem = invalidRequest("La requete contient des champs invalides.");
        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Regles de format portees par les Value Objects du domaine.
     *
     * <p>Elles completent les annotations du DTO : le format exact du code, par exemple, n'est
     * verifie que par {@code OrganizationCode}.
     */
    @ExceptionHandler(InvalidOrganizationCodeException.class)
    ProblemDetail handleInvalidCode(InvalidOrganizationCodeException exception) {
        ProblemDetail problem = invalidRequest("La requete contient des champs invalides.");
        problem.setProperty("errors", List.of(new FieldError("code", exception.getMessage())));
        return problem;
    }

    @ExceptionHandler(InvalidOrganizationNameException.class)
    ProblemDetail handleInvalidName(InvalidOrganizationNameException exception) {
        ProblemDetail problem = invalidRequest("La requete contient des champs invalides.");
        problem.setProperty("errors", List.of(new FieldError("name", exception.getMessage())));
        return problem;
    }

    /** Corps JSON absent ou malforme. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadableBody(HttpMessageNotReadableException exception) {
        return invalidRequest("Le corps de la requete est absent ou mal forme.");
    }

    /**
     * Variable de chemin du mauvais type, typiquement un UUID mal forme.
     *
     * <p>Produit un 400 et non un 404 : la requete elle-meme est incorrecte, independamment de
     * l'existence de la ressource.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        ProblemDetail problem = invalidRequest("Un parametre de la requete est mal forme.");
        problem.setProperty(
                "errors", List.of(new FieldError(exception.getName(), "La valeur fournie n'a pas le format attendu.")));
        return problem;
    }

    private ProblemDetail invalidRequest(String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Requete invalide");
        problem.setType(ProblemType.INVALID_REQUEST);
        problem.setProperty("errorCode", ErrorCode.INVALID_REQUEST);
        addCorrelationId(problem);
        return problem;
    }

    /** Relie la reponse a l'entree de journal correspondante. */
    private void addCorrelationId(ProblemDetail problem) {
        String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        if (correlationId != null) {
            problem.setProperty("correlationId", correlationId);
        }
    }
}
