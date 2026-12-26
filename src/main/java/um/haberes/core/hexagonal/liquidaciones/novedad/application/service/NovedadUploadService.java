package um.haberes.core.hexagonal.liquidaciones.novedad.application.service;

import java.util.ArrayList;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadUpload;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.NovedadUploadUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out.NovedadUploadRepository;

@Service
@RequiredArgsConstructor
public class NovedadUploadService implements NovedadUploadUseCase {
    private final NovedadUploadRepository repository;

    @Override
    public List<NovedadUpload> findAllByPendiente(Integer anho, Integer mes, Byte pendiente) {
        return repository.findAllByAnhoAndMesAndPendiente(anho, mes, pendiente);
    }

    @Override
    @Transactional
    public List<NovedadUpload> saveAll(List<NovedadUpload> novedades) {
        return repository.saveAll(novedades);
    }

    @Override
    @Transactional
    public void deleteAllByPendiente(Byte pendiente) {
        repository.deleteAllByPendiente(pendiente);
    }

    @Override
    @Transactional
    public List<NovedadUpload> reemplazarPendientes(List<NovedadUpload> novedades, boolean stepByStep) {
        repository.deleteAllByPendiente((byte) 1);
        if (stepByStep) {
            List<NovedadUpload> guardadas = new ArrayList<>(novedades.size());
            for (NovedadUpload novedad : novedades) {
                guardadas.add(repository.save(novedad));
            }
            return guardadas;
        }
        return repository.saveAll(novedades);
    }

    @Override
    public NovedadUpload add(NovedadUpload novedadUpload) {
        return repository.save(novedadUpload);
    }
}
