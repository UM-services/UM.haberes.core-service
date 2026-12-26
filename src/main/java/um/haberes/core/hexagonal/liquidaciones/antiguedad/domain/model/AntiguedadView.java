package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model;

import java.math.BigDecimal;

/** Vista de antigüedad de un legajo en un período. */
public record AntiguedadView(Integer mesesDocentes, Integer mesesAdministrativos,
                             Integer mesesEtec, BigDecimal indiceDocente,
                             BigDecimal indiceAdministrativo) {
}
