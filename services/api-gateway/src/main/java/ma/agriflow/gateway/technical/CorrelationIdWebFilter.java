package ma.agriflow.gateway.technical;

import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Cree ou reprend le correlation ID a l'entree de la plateforme, puis le transmet aux services en
 * aval.
 *
 * <p>La gateway etant le point d'entree unique, c'est ici que l'identifiant est etabli pour
 * l'ensemble du parcours d'une requete (voir ADR-0016).
 *
 * <p>Variante reactive du filtre present dans les services metier : la gateway repose sur WebFlux,
 * ou le MDC de SLF4J n'est pas utilisable de maniere fiable, l'identifiant est donc porte par les
 * attributs de l'echange.
 */
@Component
public class CorrelationIdWebFilter implements WebFilter, Ordered {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_ATTRIBUTE = "correlationId";

    /** Un identifiant fourni par un client est une donnee non fiable : il doit etre valide. */
    private static final Pattern VALID_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId =
                resolveCorrelationId(exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER));

        // L'en-tete est reecrit pour garantir que les services en aval recoivent une valeur validee.
        ServerHttpRequest mutatedRequest = exchange.getRequest()
                .mutate()
                .headers(headers -> headers.set(CORRELATION_ID_HEADER, correlationId))
                .build();

        exchange.getAttributes().put(CORRELATION_ID_ATTRIBUTE, correlationId);
        exchange.getResponse().getHeaders().set(CORRELATION_ID_HEADER, correlationId);

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private String resolveCorrelationId(String incoming) {
        if (incoming != null && VALID_CORRELATION_ID.matcher(incoming).matches()) {
            return incoming;
        }
        return UUID.randomUUID().toString();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
