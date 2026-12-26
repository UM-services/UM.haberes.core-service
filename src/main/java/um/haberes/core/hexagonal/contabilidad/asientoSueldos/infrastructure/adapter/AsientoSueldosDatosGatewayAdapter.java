package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosDatosGateway;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EjercicioView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporteView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldoView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotalView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.SeguridadSocialView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensualView;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalidaView;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in.GetSeguridadSocialUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaExternaUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetEjercicioExternoUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoAporteService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoSueldoService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoTotalService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.TotalMensualService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.TotalSalidaService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotal;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;

/** Adaptador cross-slice de las lecturas legacy del asiento de sueldos. */
@Component
@RequiredArgsConstructor
public class AsientoSueldosDatosGatewayAdapter implements AsientoSueldosDatosGateway {

    private final TotalMensualService totalMensualService;
    private final TotalSalidaService totalSalidaService;
    private final ImputadoSueldoService imputadoSueldoService;
    private final ImputadoAporteService imputadoAporteService;
    private final ImputadoTotalService imputadoTotalService;
    private final GetSeguridadSocialUseCase seguridadSocialService;
    private final GetEjercicioExternoUseCase ejercicioService;
    private final GetCuentaExternaUseCase cuentaService;

    @Override
    public List<TotalMensualView> totalesMensuales(Integer anho, Integer mes) {
        return totalMensualService.findAllByPeriodo(anho, mes).stream()
                .map(total -> new TotalMensualView(total.getCodigoId(), total.getTotal()))
                .toList();
    }

    @Override
    public List<ImputadoSueldoView> imputadosSueldo(Integer anho, Integer mes) {
        return imputadoSueldoService.findAllByPeriodo(anho, mes).stream()
                .map(AsientoSueldosDatosGatewayAdapter::sueldo)
                .toList();
    }

    @Override
    public List<ImputadoAporteView> imputadosAporte(Integer anho, Integer mes) {
        return imputadoAporteService.findAllByPeriodo(anho, mes).stream()
                .map(AsientoSueldosDatosGatewayAdapter::aporte)
                .toList();
    }

    @Override
    public ImputadoTotalView imputadoTotal(Integer anho, Integer mes) {
        ImputadoTotal total = imputadoTotalService.findByPeriodo(anho, mes);
        return total == null ? null : new ImputadoTotalView(total.getTotal());
    }

    @Override
    public Optional<SeguridadSocialView> seguridadSocial(Integer anho, Integer mes) {
        return seguridadSocialService.findByUniqueOpcional(anho, mes).map(AsientoSueldosDatosGatewayAdapter::seguridadSocial);
    }

    @Override
    public TotalSalidaView totalSalida(Integer anho, Integer mes) {
        TotalSalida salida = totalSalidaService.findByPeriodo(anho, mes);
        return salida == null ? null : new TotalSalidaView(salida.getTotalRemunerativo(),
                salida.getTotalNoRemunerativo(), salida.getTotalNeto());
    }

    @Override
    public EjercicioView ejercicio(Integer anho, Integer mes) {
        var ejercicio = ejercicioService.findByPeriodo(anho, mes);
        return ejercicio == null ? null : new EjercicioView(ejercicio.getFechaInicio(), ejercicio.getFechaFinal());
    }

    @Override
    public Map<BigDecimal, String> cuentas() {
        Map<BigDecimal, String> cuentas = new LinkedHashMap<>();
        for (var cuenta : cuentaService.findAll()) {
            if (cuenta.getNumeroCuenta() != null) {
                cuentas.put(cuenta.getNumeroCuenta(), cuenta.getNombre());
            }
        }
        return cuentas;
    }

    private static ImputadoSueldoView sueldo(ImputadoSueldo sueldo) {
        return new ImputadoSueldoView(sueldo.getCuentaSueldos(), sueldo.getTotalImputado());
    }

    private static ImputadoAporteView aporte(ImputadoAporte aporte) {
        return new ImputadoAporteView(aporte.getCuentaAportes(), aporte.getPorcentajeImputado());
    }

    private static SeguridadSocialView seguridadSocial(Object obj) {
        var entity = (um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial) obj;
        BigDecimal aportes = nvl(entity.getCc351()).add(nvl(entity.getCc352()))
                .add(nvl(entity.getCc312())).add(nvl(entity.getCc028()));
        BigDecimal leyes = nvl(entity.getCc028()).add(nvl(entity.getCc301()))
                .add(nvl(entity.getCc302())).add(nvl(entity.getCc312()))
                .add(nvl(entity.getCc351())).add(nvl(entity.getCc352()));
        return new SeguridadSocialView(aportes, leyes);
    }

    private static BigDecimal nvl(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
