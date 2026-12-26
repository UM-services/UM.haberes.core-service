package um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.model.Anotador;

public interface AnotadorUseCase {
    List<Anotador> findAllByLegajo(Long legajoId);
    List<Anotador> findPendientes(Integer anho, Integer mes);
    List<Anotador> findPendientesFiltro(Integer anho, Integer mes, String filtro);
    List<Anotador> findPendientesByFacultad(Integer facultadId, Integer anho, Integer mes);
    List<Anotador> findAutorizadosByFacultad(Integer facultadId, Integer anho, Integer mes);
    List<Anotador> findRechazadosByFacultad(Integer facultadId, Integer anho, Integer mes);
    List<Anotador> findRevisados(Integer anho, Integer mes);
    List<Anotador> findRevisadosFiltro(Integer anho, Integer mes, String filtro);
    List<Anotador> findRevisadosByFacultad(Integer facultadId, Integer anho, Integer mes);
    Anotador findByAnotadorId(Long anotadorId);
    Anotador add(Anotador anotador);
    Anotador visar(Long anotadorId, boolean autorizado, String respuesta, String ip);
    Anotador update(Anotador newAnotador, Long anotadorId);
}
