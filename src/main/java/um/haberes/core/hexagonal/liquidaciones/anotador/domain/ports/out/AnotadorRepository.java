package um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.model.Anotador;

public interface AnotadorRepository {
    List<Anotador> findAllByLegajoIdOrderByAnotadorIdDesc(Long legajoId);
    List<Anotador> findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado);
    List<Anotador> findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado, List<Long> legajos);
    List<Anotador> findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado, Integer facultadId);
    List<Anotador> findTop1000ByAnhoAndMesOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes);
    List<Anotador> findTop1000ByAnhoAndMesAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, List<Long> legajos);
    List<Anotador> findTop1000ByAnhoAndMesAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Integer facultadId);
    Optional<Anotador> findByAnotadorId(Long anotadorId);
    Anotador save(Anotador anotador);
}
