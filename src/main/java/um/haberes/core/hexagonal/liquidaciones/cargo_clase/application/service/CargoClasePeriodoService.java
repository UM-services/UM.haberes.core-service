package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception.CargoClasePeriodoException;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClasePeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClasePeriodoRepository;

@Service
@RequiredArgsConstructor
public class CargoClasePeriodoService implements CargoClasePeriodoUseCase {
    private final CargoClasePeriodoRepository repository;
    @Override public List<CargoClasePeriodo> findAllByFacultad(Integer facultadId) { return repository.findAllByFacultadIdOrderByLegajoId(facultadId); }
    @Override public List<CargoClasePeriodo> findAllByLegajo(Long legajoId) { return repository.findAllByLegajoIdOrderByCargoClasePeriodoIdDesc(legajoId); }
    @Override public CargoClasePeriodo findByCargoClasePeriodoId(Long id) { return repository.findByCargoClasePeriodoId(id).orElseThrow(() -> new CargoClasePeriodoException(id)); }
    @Override public CargoClasePeriodo add(CargoClasePeriodo c) { return repository.save(c); }
    @Override public CargoClasePeriodo update(CargoClasePeriodo newC, Long id) {
        return repository.findByCargoClasePeriodoId(id).map(c -> {
            c.setLegajoId(newC.getLegajoId()); c.setCargoClaseId(newC.getCargoClaseId());
            c.setDependenciaId(newC.getDependenciaId()); c.setFacultadId(newC.getFacultadId());
            c.setGeograficaId(newC.getGeograficaId()); c.setPeriodoDesde(newC.getPeriodoDesde());
            c.setPeriodoHasta(newC.getPeriodoHasta()); c.setHoras(newC.getHoras()); c.setValorHora(newC.getValorHora());
            c.setAplicaAdicional(newC.getAplicaAdicional()); c.setDescripcion(newC.getDescripcion());
            c.setPersona(newC.getPersona()); c.setCargoClase(newC.getCargoClase()); c.setDependencia(newC.getDependencia());
            c.setFacultad(newC.getFacultad()); c.setGeografica(newC.getGeografica());
            return repository.save(c);
        }).orElseThrow(() -> new CargoClasePeriodoException(id));
    }
    @Override public void delete(Long id) { repository.deleteByCargoClasePeriodoId(id); }
}
