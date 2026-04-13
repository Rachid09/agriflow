package ma.agriflow.crm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Les depots sont regroupes en interfaces imbriquees : leur detection doit etre activee. */
@Configuration
@EnableJpaRepositories(basePackages = "ma.agriflow.crm.infrastructure", considerNestedRepositories = true)
public class JpaConfiguration {}
