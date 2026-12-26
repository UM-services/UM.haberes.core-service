package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;

@Service
@RequiredArgsConstructor
public class ImputadoAporteService {
    private final VistasAsientoRepository repository;
    public List<ImputadoAporte> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllImputadoAporteByPeriodo(anho, mes);
    }
}
