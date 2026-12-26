package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionNoDocente;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionNoDocenteRepository;

@Service
@RequiredArgsConstructor
public class CargoLiquidacionNoDocenteService {
    private final CargoLiquidacionNoDocenteRepository repository;

    public List<CargoLiquidacionNoDocente> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }
}
