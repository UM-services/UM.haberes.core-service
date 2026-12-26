package um.haberes.core.hexagonal.etec.hora_escala.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos mínimos de la categoría que valida un tramo de la escala de horas ETEC.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaEscalaHoraEtec {

    private Integer categoriaId;

    private String nombre;

    private Byte etecHoras;
}
