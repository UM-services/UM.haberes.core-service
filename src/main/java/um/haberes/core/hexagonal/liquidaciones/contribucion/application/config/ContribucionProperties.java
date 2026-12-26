package um.haberes.core.hexagonal.liquidaciones.contribucion.application.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/** Configuración del recibo que consume el cálculo de contribuciones. */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.recibo")
public class ContribucionProperties {

    /** Tolerancia en pesos para conciliar el cálculo contra el F.931. */
    private BigDecimal conciliacionTolerancia = BigDecimal.ONE;
}
