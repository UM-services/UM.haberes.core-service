package um.haberes.core.hexagonal.configuracion.recibo.application.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Flags de la entrega del recibo. Las opciones nuevas son aditivas: con los flags apagados
 * el circuito existente (LSD legacy, bono y control) sigue funcionando igual.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.recibo")
public class ReciboProperties {

    private boolean enabled = true;

    private boolean lsdV2Enabled = true;

    /** Tolerancia en pesos para conciliar el recibo contra el F.931. */
    private BigDecimal conciliacionTolerancia = BigDecimal.ONE;
}
