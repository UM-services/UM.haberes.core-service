package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetallePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetallePeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseDetallePeriodoRepository;

@Service
@RequiredArgsConstructor
public class CargoClaseDetallePeriodoService implements CargoClaseDetallePeriodoUseCase {
    private final CargoClaseDetallePeriodoRepository repository;
    @Override public List<CargoClaseDetallePeriodo> findAllLiquidadoByPeriodoResto(Integer anho, Integer mes) {
        return repository.findAllByLiquidadoAndPeriodoGreaterThanEqual((byte) 0, anho * 100L + mes);
    }
}
