package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CodigoGrupo {
    private Integer codigoId = null;
    @Builder.Default
    private Byte remunerativo = 0;
    @Builder.Default
    private Byte noRemunerativo = 0;
    @Builder.Default
    private Byte deduccion = 0;
    @Builder.Default
    private Byte total = 0;
    private CodigoGrupoCodigo codigo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
