package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.ImputadoTotalException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotal;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;

@Service
@RequiredArgsConstructor
public class ImputadoTotalService {
    private final VistasAsientoRepository repository;
    public ImputadoTotal findByPeriodo(Integer anho, Integer mes) {
        return repository.findImputadoTotalByPeriodo(anho, mes).orElseThrow(() -> new ImputadoTotalException(anho, mes));
    }
}
