package um.haberes.core.hexagonal.liquidaciones.contribucion.application.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ContribucionProperties.class)
public class ContribucionConfiguration {
}
