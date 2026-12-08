package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;
import java.util.List;

/** Snapshot inmutable del recibo, listo para persistir y renderizar. */
public record ReciboContenido(Integer anho, Integer mes, String tipo, String numero,
                              Empleador empleador, Trabajador trabajador, Periodo periodo,
                              List<Linea> remunerativos, List<Linea> noRemunerativos,
                              List<Linea> deducciones, List<Linea> contribuciones,
                              BigDecimal totalRemunerativo, BigDecimal totalNoRemunerativo,
                              BigDecimal totalDeduccion, BigDecimal totalContribuciones,
                              BigDecimal neto, BigDecimal costoTotalEmpleador) {

    public ReciboContenido {
        remunerativos = list(remunerativos);
        noRemunerativos = list(noRemunerativos);
        deducciones = list(deducciones);
        contribuciones = list(contribuciones);
    }

    private static <T> List<T> list(List<T> value) {
        return value == null ? List.of() : List.copyOf(value);
    }

    public record Empleador(String razonSocial, String cuit, String domicilio, String localidad) {
    }

    public record Trabajador(Long legajoId, String cuil, String documento, String apellidoNombre,
                             String categoria, String fechaIngreso, String antiguedad) {
    }

    public record Periodo(String fechaDesde, String fechaHasta, String fechaPago,
                          String fechaDeposito) {
    }

    public record Linea(String seccion, String codigo, String nombre, BigDecimal cantidad,
                        String unidad, BigDecimal baseCalculo, BigDecimal porcentaje,
                        BigDecimal importe, String rubro) {
    }
}
