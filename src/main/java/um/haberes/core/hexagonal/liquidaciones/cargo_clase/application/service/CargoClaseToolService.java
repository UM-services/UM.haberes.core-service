package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.Clase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseToolUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.AcreditacionCargoClaseGateway;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
@Slf4j
public class CargoClaseToolService implements CargoClaseToolUseCase {
    private final ClaseService claseService;
    private final CargoClaseService cargoClaseService;
    private final CargoClaseDetalleService cargoClaseDetalleService;
    private final CargoClaseDetallePeriodoService cargoClaseDetallePeriodoService;
    private final CargoClasePeriodoService cargoClasePeriodoService;
    private final AcreditacionCargoClaseGateway acreditacionGateway;

    @Override
    @Transactional
    public void updateValorHora(Integer anho, Integer mes) {
        Map<Integer, Clase> clases = claseService.findAll().stream().collect(Collectors.toMap(Clase::getClaseId, c -> c));
        Map<Long, CargoClase> cargoclases = cargoClaseService.findAll().stream().collect(Collectors.toMap(CargoClase::getCargoClaseId, c -> c));
        List<CargoClaseDetalle> detalles = cargoClaseDetalleService.findAllByCargoClaseDetalleIdIn(
                cargoClaseDetallePeriodoService.findAllLiquidadoByPeriodoResto(anho, mes).stream()
                        .map(d -> d.getCargoClaseDetalleId()).toList());
        for (CargoClaseDetalle detalle : detalles) {
            Clase clase = clases.get(cargoclases.get(detalle.getCargoClaseId()).getClaseId());
            detalle.setValorHora(clase.getValorHora());
        }
        cargoClaseDetalleService.saveAll(detalles);
    }

    @Override
    @Transactional
    public String deleteCargo(Long cargoClasePeriodoId) {
        List<CargoClaseDetalle> detalles = cargoClaseDetalleService.findAllByCargoClasePeriodo(cargoClasePeriodoId);
        for (CargoClaseDetalle detalle : detalles) {
            if (acreditacionGateway.acreditado(detalle.getAnho(), detalle.getMes())) {
                return "ERROR: Hay un Período ACREDITADO entre los LIMITES Indicados . . .";
            }
        }
        cargoClaseDetalleService.deleteAllByCargoClasePeriodoId(cargoClasePeriodoId);
        cargoClasePeriodoService.delete(cargoClasePeriodoId);
        return "Ok";
    }

    @Override
    @Transactional
    public String addCargo(CargoClasePeriodo cargoClasePeriodo) {
        List<Periodo> periodos = Periodo.makePeriodos(cargoClasePeriodo.getPeriodoDesde(), cargoClasePeriodo.getPeriodoHasta());
        for (Periodo periodo : periodos) {
            if (acreditacionGateway.acreditado(periodo.getAnho(), periodo.getMes())) {
                return "ERROR: Hay un Período ACREDITADO entre los LIMITES Indicados . . .";
            }
        }
        CargoClase cargoClase = cargoClaseService.findByCargoClaseId(cargoClasePeriodo.getCargoClaseId());
        Clase clase = claseService.findByClaseId(cargoClase.getClaseId());
        cargoClasePeriodo.setValorHora(clase.getValorHora());
        cargoClasePeriodo = cargoClasePeriodoService.add(cargoClasePeriodo);
        List<CargoClaseDetalle> detalles = new ArrayList<>();
        for (Periodo periodo : periodos) {
            detalles.add(CargoClaseDetalle.builder().legajoId(cargoClasePeriodo.getLegajoId())
                    .anho(periodo.getAnho()).mes(periodo.getMes()).cargoClaseId(cargoClasePeriodo.getCargoClaseId())
                    .dependenciaId(cargoClasePeriodo.getDependenciaId()).facultadId(cargoClasePeriodo.getFacultadId())
                    .geograficaId(cargoClasePeriodo.getGeograficaId()).horas(cargoClasePeriodo.getHoras())
                    .valorHora(clase.getValorHora()).aplicaAdicional(cargoClasePeriodo.getAplicaAdicional())
                    .cargoClasePeriodoId(cargoClasePeriodo.getCargoClasePeriodoId()).liquidado((byte) 0).build());
        }
        cargoClaseDetalleService.saveAll(detalles);
        return "Ok";
    }

    @Override
    @Transactional
    public String changeHasta(Long cargoClasePeriodoId, Integer anhoHasta, Integer mesHasta) {
        CargoClasePeriodo cargoClasePeriodo;
        try { cargoClasePeriodo = cargoClasePeriodoService.findByCargoClasePeriodoId(cargoClasePeriodoId); }
        catch (RuntimeException e) { return "ERROR: No EXISTE el CargoEntity . . ."; }
        Long periodoHastaSaved = cargoClasePeriodo.getPeriodoHasta();
        List<Periodo> nuevos = Periodo.makePeriodos(Periodo.nextPeriodo(periodoHastaSaved).toLong(),
                Periodo.builder().anho(anhoHasta).mes(mesHasta).build().toLong());
        Long periodoDesde2Delete = Periodo.nextMonth(anhoHasta, mesHasta).toLong();
        List<CargoClaseDetalle> detalles = cargoClaseDetalleService.findAllByCargoClasePeriodo(cargoClasePeriodoId);
        for (CargoClaseDetalle detalle : detalles) {
            Long periodo = Periodo.builder().anho(detalle.getAnho()).mes(detalle.getMes()).build().toLong();
            if (periodoDesde2Delete <= periodo && periodoHastaSaved >= periodo) {
                if (acreditacionGateway.acreditado(detalle.getAnho(), detalle.getMes())) {
                    return "ERROR: Hay un Período ACREDITADO entre los LIMITES Indicados . . .";
                }
            }
        }
        for (Periodo periodo : nuevos) {
            if (acreditacionGateway.acreditado(periodo.getAnho(), periodo.getMes())) {
                return "ERROR: Hay un Período ACREDITADO entre los LIMITES Indicados . . .";
            }
        }
        cargoClasePeriodo.setPeriodoHasta(Periodo.builder().anho(anhoHasta).mes(mesHasta).build().toLong());
        cargoClasePeriodo = cargoClasePeriodoService.update(cargoClasePeriodo, cargoClasePeriodoId);
        CargoClase cargoClase = cargoClaseService.findByCargoClaseId(cargoClasePeriodo.getCargoClaseId());
        Clase clase = claseService.findByClaseId(cargoClase.getClaseId());
        for (CargoClaseDetalle detalle : detalles) {
            Long periodo = Periodo.builder().anho(detalle.getAnho()).mes(detalle.getMes()).build().toLong();
            if (periodoDesde2Delete <= periodo && periodoHastaSaved >= periodo) {
                cargoClaseDetalleService.delete(detalle.getCargoClaseDetalleId());
            }
        }
        detalles = new ArrayList<>();
        for (Periodo periodo : nuevos) {
            detalles.add(CargoClaseDetalle.builder().legajoId(cargoClasePeriodo.getLegajoId())
                    .anho(periodo.getAnho()).mes(periodo.getMes()).cargoClaseId(cargoClasePeriodo.getCargoClaseId())
                    .dependenciaId(cargoClasePeriodo.getDependenciaId()).facultadId(cargoClasePeriodo.getFacultadId())
                    .geograficaId(cargoClasePeriodo.getGeograficaId()).horas(cargoClasePeriodo.getHoras())
                    .valorHora(clase.getValorHora()).aplicaAdicional(cargoClasePeriodo.getAplicaAdicional())
                    .cargoClasePeriodoId(cargoClasePeriodoId).liquidado((byte) 0).build());
        }
        cargoClaseDetalleService.saveAll(detalles);
        return "Ok";
    }
}
