package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.TotalMensualException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;

@Service
@RequiredArgsConstructor
public class TotalMensualService {
    private final VistasAsientoRepository repository;
    public List<TotalMensual> findAllByPeriodo(Integer anho, Integer mes) { return repository.findAllTotalMensualByPeriodo(anho, mes); }
    public TotalMensual findByUnique(Integer anho, Integer mes, Integer codigoId) {
        return repository.findTotalMensualByUnique(anho, mes, codigoId)
                .orElseThrow(() -> new TotalMensualException(anho, mes, codigoId));
    }
}
