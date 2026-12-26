package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;

public record CargoConClaseView(Long cargoClaseDetalleId, Integer anho, Integer mes, String descripcion,
                                String facultadReducido, String sedeNombre, Long periodoDesde,
                                Long periodoHasta, int horas, BigDecimal valorHora) {
}
