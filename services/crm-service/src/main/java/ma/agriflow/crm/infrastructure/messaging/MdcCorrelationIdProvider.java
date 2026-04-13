package ma.agriflow.crm.infrastructure.messaging;

import java.util.Optional;
import ma.agriflow.crm.application.event.CorrelationIdProvider;
import ma.agriflow.crm.technical.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/** Lit le correlation ID place dans le MDC par {@link CorrelationIdFilter}. */
@Component
public class MdcCorrelationIdProvider implements CorrelationIdProvider {

    @Override
    public Optional<String> current() {
        return Optional.ofNullable(MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
    }
}
