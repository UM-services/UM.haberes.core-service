package um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SeguridadSocial {
    private Long seguridadSocialId;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private BigDecimal cc351 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cc301 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cc352 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cc302 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cc312 = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cc028 = BigDecimal.ZERO;
    private LocalDateTime created;
    private LocalDateTime updated;
}
