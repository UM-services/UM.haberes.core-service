package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;

public record CargoConClaseView(Long cargoClaseDetalleId, Integer anho, Integer mes, String descripcion,
                                String facultadReducido, String sedeNombre, Long periodoDesde,
                                Long periodoHasta, int horas, BigDecimal valorHora) {
}
