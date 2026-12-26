package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;

/** Vista de antigüedad consumida por la ficha individual. */
public record AntiguedadView(Integer mesesDocentes, Integer mesesAdministrativos,
                             Integer mesesEtec, BigDecimal indiceDocente,
                             BigDecimal indiceAdministrativo) {
}
