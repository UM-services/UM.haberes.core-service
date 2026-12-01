package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.job;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config.AsientoSueldosJobProperties;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.AsientoSueldosJobService;

/**
 * Un job EN_PROCESO al arrancar quedó huérfano por el reinicio: se marca ERROR para que el
 * usuario lo reintente. En multi-instancia se desactiva con {@code reset-on-startup=false}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsientoSueldosJobStartupRunner implements ApplicationRunner {

    private final AsientoSueldosJobService jobService;
    private final AsientoSueldosJobProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isResetOnStartup()) {
            return;
        }
        int total = jobService.resetOnStartup();
        if (total > 0) {
            log.warn("Imputaciones individuales: {} job(s) EN_PROCESO marcados ERROR al iniciar", total);
        }
    }
}
