package um.haberes.core.hexagonal.configuracion.conversionlog.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ConversionLog {
    private Long version;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    private LocalDateTime created;
    private LocalDateTime updated;

    public ConversionLog(Long version, int anho, int mes) {
        this.version = version;
        this.anho = anho;
        this.mes = mes;
    }
}
