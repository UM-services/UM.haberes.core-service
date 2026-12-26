package um.haberes.core.hexagonal.etec.presentismo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos mínimos de la asignación de cargo ETEC consultados al validar una pérdida de
 * presentismo.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtecAsignacionCargoPresentismo {

    private Long asignacionCargoId;

    private Long legajoId;

    private Integer categoriaId;

    private Integer dependenciaId;
}
