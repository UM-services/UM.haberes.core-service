package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;

@Service
@RequiredArgsConstructor
public class ImputadoSueldoService {
    private final VistasAsientoRepository repository;
    public List<ImputadoSueldo> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllImputadoSueldoByPeriodo(anho, mes);
    }
}
