package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.job;

import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config.AsientoSueldosJobProperties;

@Configuration
@EnableConfigurationProperties(AsientoSueldosJobProperties.class)
public class AsientoSueldosJobConfiguration {

    @Bean(name = "asientoSueldosExecutor")
    public TaskExecutor asientoSueldosExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(4);
        executor.setThreadNamePrefix("asiento-sueldos-job-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
