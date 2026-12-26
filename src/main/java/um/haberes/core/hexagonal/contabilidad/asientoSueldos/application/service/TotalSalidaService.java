package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.TotalSalidaException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;

@Service
@RequiredArgsConstructor
public class TotalSalidaService {
    private final VistasAsientoRepository repository;
    public TotalSalida findByPeriodo(Integer anho, Integer mes) {
        return repository.findTotalSalidaByPeriodo(anho, mes).orElseThrow(() -> new TotalSalidaException(anho, mes));
    }
}
