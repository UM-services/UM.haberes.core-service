package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception.CargoClaseDetalleException;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoConClaseView;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.GetCargosConClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseDetalleRepository;

@Service
@RequiredArgsConstructor
public class CargoClaseDetalleService implements CargoClaseDetalleUseCase, GetCargosConClaseUseCase {
    private static final String SEPARADOR = " - ";
    private final CargoClaseDetalleRepository repository;

    @Override public List<CargoClaseDetalle> findAllByLegajo(Long legajoId, Integer anho, Integer mes) { return repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes); }
    @Override public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) { return repository.existsByLegajoIdAndAnhoAndMes(legajoId, anho, mes); }
    @Override public List<CargoClaseDetalle> findAllByLegajoAndFacultad(Long legajoId, Integer anho, Integer mes, Integer facultadId) { return repository.findAllByLegajoIdAndAnhoAndMesAndFacultadId(legajoId, anho, mes, facultadId); }
    @Override public List<CargoClaseDetalle> findAllByFacultad(Integer facultadId, Integer anho, Integer mes) { return repository.findAllByFacultadIdAndAnhoAndMes(facultadId, anho, mes); }
    @Override public List<CargoClaseDetalle> findAllByPeriodo(Integer anho, Integer mes) { return repository.findAllByAnhoAndMes(anho, mes); }
    @Override public List<CargoClaseDetalle> findAllByCargoClaseDetalleIdIn(List<Long> ids) { return repository.findAllByCargoClaseDetalleIdIn(ids); }
    @Override public List<CargoClaseDetalle> findAllByCargoClasePeriodo(Long cargoClasePeriodoId) { return repository.findAllByCargoClasePeriodoIdOrderByCargoClaseDetalleId(cargoClasePeriodoId); }
    @Override public List<CargoClaseDetalle> findAllByCargoClase(Long cargoClaseId, Integer anho, Integer mes) { return repository.findAllByCargoClaseIdAndAnhoAndMesOrderByLegajoId(cargoClaseId, anho, mes); }
    @Override public List<CargoClaseDetalle> findAllByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
    @Override public List<CargoClaseDetalle> saveAll(List<CargoClaseDetalle> detalles) { return repository.saveAll(detalles); }
    @Override public CargoClaseDetalle add(CargoClaseDetalle detalle) { return repository.save(detalle); }
    @Override public CargoClaseDetalle update(CargoClaseDetalle newDetalle, Long id) {
        return repository.findByCargoClaseDetalleId(id).map(d -> {
            d.setLegajoId(newDetalle.getLegajoId()); d.setAnho(newDetalle.getAnho()); d.setMes(newDetalle.getMes());
            d.setCargoClaseId(newDetalle.getCargoClaseId()); d.setDependenciaId(newDetalle.getDependenciaId());
            d.setFacultadId(newDetalle.getFacultadId()); d.setGeograficaId(newDetalle.getGeograficaId());
            d.setHoras(newDetalle.getHoras()); d.setValorHora(newDetalle.getValorHora());
            d.setAplicaAdicional(newDetalle.getAplicaAdicional()); d.setCargoClasePeriodoId(newDetalle.getCargoClasePeriodoId());
            d.setLiquidado(newDetalle.getLiquidado()); d.setPersona(newDetalle.getPersona());
            d.setCargoClase(newDetalle.getCargoClase()); d.setDependencia(newDetalle.getDependencia());
            d.setFacultad(newDetalle.getFacultad()); d.setGeografica(newDetalle.getGeografica());
            d.setCargoClasePeriodo(newDetalle.getCargoClasePeriodo());
            return repository.save(d);
        }).orElseThrow(() -> new CargoClaseDetalleException(id));
    }
    @Override @Transactional public void delete(Long id) { repository.deleteByCargoClaseDetalleId(id); }
    @Override @Transactional public void deleteAllByCargoClasePeriodoId(Long cargoClasePeriodoId) { repository.deleteAllByCargoClasePeriodoId(cargoClasePeriodoId); }
    @Override public List<CargoConClaseView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return findAllByLegajo(legajoId, anho, mes).stream().map(this::toView).toList();
    }
    @Override public boolean tieneCargos(Long legajoId, Integer anho, Integer mes) {
        return !findAllByLegajo(legajoId, anho, mes).isEmpty();
    }
    private CargoConClaseView toView(CargoClaseDetalle d) {
        var periodo = d.getCargoClasePeriodo();
        int horas = periodo != null ? periodo.getHoras() : d.getHoras();
        BigDecimal valorHora = periodo != null && periodo.getValorHora() != null ? periodo.getValorHora() : d.getValorHora();
        String descripcion = descripcion(d);
        return new CargoConClaseView(d.getCargoClaseDetalleId(), d.getAnho(), d.getMes(),
                descripcion,
                d.getFacultad() == null ? null : d.getFacultad().getReducido(),
                d.getGeografica() == null ? null : d.getGeografica().getNombre(),
                periodo == null ? null : periodo.getPeriodoDesde(), periodo == null ? null : periodo.getPeriodoHasta(),
                horas, valorHora);
    }
    private String descripcion(CargoClaseDetalle d) {
        if (d.getCargoClase() == null) return "";
        String nombre = d.getCargoClase().getNombre() == null ? "" : d.getCargoClase().getNombre();
        if (d.getCargoClase().getClase() == null || d.getCargoClase().getClase().getNombre() == null) return nombre;
        return nombre + SEPARADOR + d.getCargoClase().getClase().getNombre();
    }
}
