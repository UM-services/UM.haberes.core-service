package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.job;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.config.ArchivoAcreditacionJobProperties;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service.ArchivoAcreditacionJobService;

/**
 * En el despliegue de una instancia, un job EN_PROCESO al arrancar quedó huérfano por el
 * reinicio. Se marca ERROR para que el usuario lo reintente. En multi-instancia se desactiva
 * con reset-on-startup=false.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ArchivoAcreditacionJobStartupRunner implements ApplicationRunner {

    private final ArchivoAcreditacionJobService jobService;
    private final ArchivoAcreditacionJobProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isResetOnStartup()) {
            return;
        }
        int total = jobService.resetOnStartup();
        if (total > 0) {
            log.warn("Archivo de acreditación: {} job(s) EN_PROCESO marcados ERROR al iniciar", total);
        }
    }
}
