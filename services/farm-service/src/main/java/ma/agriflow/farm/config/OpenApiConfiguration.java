package ma.agriflow.farm.config;

import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documente l'en-tete X-Tenant-Id sur les operations metier (ADR-0022). */
@Configuration
public class OpenApiConfiguration {

    @Bean
    OperationCustomizer tenantHeader() {
        return (operation, handlerMethod) -> {
            if (handlerMethod.getBeanType().getPackageName().endsWith(".api")) {
                operation.addParametersItem(new HeaderParameter()
                        .name("X-Tenant-Id")
                        .required(true)
                        .description("Organisation courante, verifiee contre les adhesions de l'utilisateur")
                        .schema(new StringSchema().format("uuid")));
            }
            return operation;
        };
    }
}
