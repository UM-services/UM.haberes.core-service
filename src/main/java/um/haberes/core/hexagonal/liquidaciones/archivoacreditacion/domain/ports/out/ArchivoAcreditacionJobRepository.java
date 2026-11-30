package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;

public interface ArchivoAcreditacionJobRepository {

    ArchivoAcreditacionJob save(ArchivoAcreditacionJob job);

    Optional<ArchivoAcreditacionJob> findById(String jobId);

    List<ArchivoAcreditacionJob> findAllByPeriodo(Integer anho, Integer mes, BancoArchivoAcreditacion banco);

    Optional<ArchivoAcreditacionJob> findActivo(Integer anho, Integer mes, BancoArchivoAcreditacion banco);

    boolean existsActivo(Integer anho, Integer mes, BancoArchivoAcreditacion banco);

    Optional<ArchivoAcreditacionJob> claimNextPending();

    Optional<ArchivoAcreditacionJob> findUltimoCompletadoCompleto(Integer anho, Integer mes, LocalDate fechaPago,
            BancoArchivoAcreditacion banco);

    void saveContenido(String jobId, byte[] contenido, String nombreArchivo, String hashSha256);

    Optional<ContenidoArchivoAcreditacion> findContenido(String jobId);

    boolean existsContenido(String jobId);

    void deleteContenidoBefore(LocalDateTime limite);

    int deleteFinalizadosBefore(LocalDateTime limite);

    int marcarErrorProcesosVencidos(LocalDateTime heartbeatLimite, String mensaje);

    int marcarErrorProcesosEnCurso(String mensaje);
}
