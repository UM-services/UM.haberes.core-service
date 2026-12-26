package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EjercicioView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporteView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldoView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotalView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.SeguridadSocialView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensualView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalidaView;

/** Insumos legacy del asiento de sueldos, encapsulados en un contrato de lectura. */
public interface AsientoSueldosDatosGateway {

    List<TotalMensualView> totalesMensuales(Integer anho, Integer mes);

    List<ImputadoSueldoView> imputadosSueldo(Integer anho, Integer mes);

    List<ImputadoAporteView> imputadosAporte(Integer anho, Integer mes);

    ImputadoTotalView imputadoTotal(Integer anho, Integer mes);

    Optional<SeguridadSocialView> seguridadSocial(Integer anho, Integer mes);

    TotalSalidaView totalSalida(Integer anho, Integer mes);

    EjercicioView ejercicio(Integer anho, Integer mes);

    Map<BigDecimal, String> cuentas();
}
