package ma.agriflow.organization.technical;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Gestion uniforme des erreurs techniques, au format RFC 7807 (ProblemDetail).
 *
 * <p>Ce gestionnaire ne traite que les erreurs TECHNIQUES inattendues. Les erreurs metier seront
 * gerees par les bounded contexts concernes, selon
 * docs/04-conventions/04-conventions-erreurs.md.
 *
 * <p>Regle de securite : le detail d'une exception interne n'est jamais renvoye au client, afin de ne
 * pas divulguer la structure interne du service. Le correlation ID permet de relier la reponse a
 * l'entree de journal correspondante.
 */
@RestControllerAdvice
public class TechnicalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TechnicalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpectedException(Exception exception, HttpServletRequest request) {
        String correlationId = MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY);

        log.error("Erreur technique inattendue sur {} {}", request.getMethod(), request.getRequestURI(), exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur technique inattendue est survenue. Communiquez le correlationId au support.");
        problem.setTitle("Erreur technique");
        problem.setType(URI.create("https://agriflow.ma/problems/erreur-technique"));
        problem.setProperty("correlationId", correlationId);

        return problem;
    }
}
