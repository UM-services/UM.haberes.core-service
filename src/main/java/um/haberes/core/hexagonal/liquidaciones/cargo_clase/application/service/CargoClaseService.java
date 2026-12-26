package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception.CargoClaseException;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseRepository;

@Service
@RequiredArgsConstructor
public class CargoClaseService implements CargoClaseUseCase {
    private final CargoClaseRepository repository;
    @Override public List<CargoClase> findAll() { return repository.findAll(); }
    @Override public CargoClase findByCargoClaseId(Long cargoClaseId) { return repository.findByCargoClaseId(cargoClaseId).orElseThrow(() -> new CargoClaseException(cargoClaseId)); }
    @Override public CargoClase add(CargoClase cargoClase) { return repository.save(cargoClase); }
    @Override public CargoClase update(CargoClase newCargoClase, Long cargoClaseId) {
        return repository.findByCargoClaseId(cargoClaseId).map(c -> {
            c.setNombre(newCargoClase.getNombre()); c.setClaseId(newCargoClase.getClaseId()); c.setClase(newCargoClase.getClase());
            return repository.save(c);
        }).orElseThrow(() -> new CargoClaseException(cargoClaseId));
    }
}
