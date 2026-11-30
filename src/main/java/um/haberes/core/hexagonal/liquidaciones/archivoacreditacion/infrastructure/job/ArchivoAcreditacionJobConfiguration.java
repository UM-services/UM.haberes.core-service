package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.job;

import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.config.ArchivoAcreditacionJobProperties;

@Configuration
@EnableConfigurationProperties(ArchivoAcreditacionJobProperties.class)
public class ArchivoAcreditacionJobConfiguration {

    @Bean(name = "acreditacionArchivoExecutor")
    public TaskExecutor acreditacionArchivoExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(4);
        executor.setThreadNamePrefix("acreditacion-archivo-job-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
