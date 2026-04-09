package ma.agriflow.farm.api;

import java.net.URI;
import java.util.List;
import ma.agriflow.farm.application.tenancy.TenantExceptions;
import ma.agriflow.farm.domain.FarmNotFoundException;
import ma.agriflow.farm.domain.FarmRuleViolationException;
import ma.agriflow.farm.technical.CorrelationIdFilter;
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

/** Erreurs metier au format RFC 9457 (voir docs/04-conventions/04-conventions-erreurs.md). */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FarmExceptionHandler {

    private static final String PREFIX = "urn:agriflow:problem:";

    public record FieldError(String field, String message) {}

    @ExceptionHandler(TenantExceptions.TenantNotSelected.class)
    ProblemDetail tenantNotSelected(RuntimeException e) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Organisation non selectionnee",
                "tenant-not-selected",
                "TENANT_NOT_SELECTED",
                e);
    }

    @ExceptionHandler(TenantExceptions.TenantAccessDenied.class)
    ProblemDetail tenantDenied(RuntimeException e) {
        return problem(HttpStatus.FORBIDDEN, "Acces refuse", "tenant-access-denied", "TENANT_ACCESS_DENIED", e);
    }

    @ExceptionHandler(TenantExceptions.TenantSuspended.class)
    ProblemDetail tenantSuspended(RuntimeException e) {
        return problem(
                HttpStatus.CONFLICT, "Organisation suspendue", "organization-suspended", "ORGANIZATION_SUSPENDED", e);
    }

    @ExceptionHandler(FarmNotFoundException.class)
    ProblemDetail notFound(RuntimeException e) {
        return problem(HttpStatus.NOT_FOUND, "Ressource introuvable", "resource-not-found", "RESOURCE_NOT_FOUND", e);
    }

    @ExceptionHandler(FarmRuleViolationException.class)
    ProblemDetail rule(RuntimeException e) {
        return problem(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Regle metier non respectee",
                "farm-rule-violation",
                "FARM_RULE_VIOLATION",
                e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException e) {
        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST,
                "Requete invalide",
                "invalid-request",
                "INVALID_REQUEST",
                new IllegalArgumentException("La requete contient des champs invalides."));
        problem.setProperty(
                "errors",
                e.getBindingResult().getFieldErrors().stream()
                        .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                        .toList());
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail unreadable(Exception e) {
        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST,
                "Requete invalide",
                "invalid-request",
                "INVALID_REQUEST",
                new IllegalArgumentException("La requete est mal formee."));
        problem.setProperty("errors", List.of());
        return problem;
    }

    private static ProblemDetail problem(
            HttpStatus status, String title, String type, String code, RuntimeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setTitle(title);
        problem.setType(URI.create(PREFIX + type));
        problem.setProperty("errorCode", code);
        String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);
        if (correlationId != null) {
            problem.setProperty("correlationId", correlationId);
        }
        return problem;
    }
}
