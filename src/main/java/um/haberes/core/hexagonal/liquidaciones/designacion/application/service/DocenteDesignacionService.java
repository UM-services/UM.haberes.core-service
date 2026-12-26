package um.haberes.core.hexagonal.liquidaciones.designacion.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.DocenteDesignacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out.DocenteDesignacionRepository;

@Service
@RequiredArgsConstructor
public class DocenteDesignacionService {
    private final DocenteDesignacionRepository repository;

    public List<DocenteDesignacion> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    public List<DocenteDesignacion> findAllByLegajo(Long legajoId, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
}
