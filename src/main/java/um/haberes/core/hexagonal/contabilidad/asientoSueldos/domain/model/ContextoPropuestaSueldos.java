package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Insumos ya resueltos para el motor de propuesta.
 *
 * <p>Es deliberadamente independiente de los servicios y entidades: el builder es dominio puro
 * y se puede probar con un período dorado sin levantar Spring.</p>
 */
public record ContextoPropuestaSueldos(
        Integer anho,
        Integer mes,
        BigDecimal sueldosOriginal,
        BigDecimal sueldosAjustado,
        BigDecimal totalNeto,
        BigDecimal totalAportes,
        BigDecimal totalLeyesSociales,
        List<SueldoImputado> sueldos,
        List<AporteImputado> aportes,
        Map<Integer, BigDecimal> totalesPorCodigo,
        List<AsientoSueldosLinea> lineasExistentes,
        List<AsientoSueldosLinea> lineasManuales,
        Map<BigDecimal, String> cuentas) {

    /** Cuenta y total imputado de {@code vw_imputado_sueldo}. */
    public record SueldoImputado(BigDecimal cuenta, BigDecimal importe) {
    }

    /** Cuenta de aportes y porcentaje imputado de {@code vw_imputado_aporte}. */
    public record AporteImputado(BigDecimal cuenta, BigDecimal porcentaje) {
    }
}
