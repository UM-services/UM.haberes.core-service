package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionDocente;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionDocenteRepository;

@Service
@RequiredArgsConstructor
public class CargoLiquidacionDocenteService {
    private final CargoLiquidacionDocenteRepository repository;

    public List<CargoLiquidacionDocente> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }
}
