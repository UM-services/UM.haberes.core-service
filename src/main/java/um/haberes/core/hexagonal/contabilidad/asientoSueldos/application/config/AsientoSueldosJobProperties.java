package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "haberes.asiento-sueldos.job")
public class AsientoSueldosJobProperties {

    private long delayMs = 5000;

    private long staleMinutes = 15;

    private long recoveryDelayMs = 300000;

    private boolean resetOnStartup = true;

    private int retencionJobDias = 365;

    private int progresoCadaLegajos = 25;
}
