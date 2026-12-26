package um.haberes.core.hexagonal.liquidaciones.inasistencia.application.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.application.exception.InasistenciaDescuentoException;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.InasistenciaDescuento;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.in.GetInasistenciaDescuentoUseCase;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out.InasistenciaDescuentoRepository;

@Service
@RequiredArgsConstructor
public class InasistenciaDescuentoService implements GetInasistenciaDescuentoUseCase {
    private final InasistenciaDescuentoRepository repository;

    @Override
    public InasistenciaDescuento findByInasistencias(Integer facultadId, Integer geograficaId, Integer inasistencias) {
        return repository.findByFacultadIdAndGeograficaIdAndDesdeGreaterThanEqualAndHastaLessThanEqual(
                facultadId, geograficaId, inasistencias, inasistencias)
                .orElseThrow(() -> new InasistenciaDescuentoException(facultadId, geograficaId, inasistencias));
    }
}
