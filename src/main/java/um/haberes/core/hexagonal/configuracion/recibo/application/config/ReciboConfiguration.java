package um.haberes.core.hexagonal.configuracion.recibo.application.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ReciboProperties.class)
public class ReciboConfiguration {
}
