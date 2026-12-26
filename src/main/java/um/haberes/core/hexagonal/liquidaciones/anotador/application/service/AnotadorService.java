package um.haberes.core.hexagonal.liquidaciones.anotador.application.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.anotador.application.exception.AnotadorException;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.model.Anotador;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.in.AnotadorUseCase;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out.AnotadorPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out.AnotadorRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnotadorService implements AnotadorUseCase {
    private final AnotadorRepository repository;
    private final AnotadorPersonaGateway personaGateway;

    @Override
    public List<Anotador> findAllByLegajo(Long legajoId) {
        return repository.findAllByLegajoIdOrderByAnotadorIdDesc(legajoId);
    }

    @Override
    public List<Anotador> findPendientes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, (byte) 0, (byte) 0);
    }

    @Override
    public List<Anotador> findPendientesFiltro(Integer anho, Integer mes, String filtro) {
        List<Long> legajos = personaGateway.findLegajoIdsByFiltro(filtro);
        log.debug("Legajos -> {}", legajos);
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, (byte) 0, (byte) 0, legajos);
    }

    @Override
    public List<Anotador> findPendientesByFacultad(Integer facultadId, Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, (byte) 0, (byte) 0, facultadId);
    }

    @Override
    public List<Anotador> findAutorizadosByFacultad(Integer facultadId, Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, (byte) 1, (byte) 0, facultadId);
    }

    @Override
    public List<Anotador> findRechazadosByFacultad(Integer facultadId, Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, (byte) 0, (byte) 1, facultadId);
    }

    @Override
    public List<Anotador> findRevisados(Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes).stream()
                .filter(anotador -> anotador.getAutorizado() == 1 || anotador.getRechazado() == 1)
                .collect(Collectors.toList());
    }

    @Override
    public List<Anotador> findRevisadosFiltro(Integer anho, Integer mes, String filtro) {
        List<Long> legajos = personaGateway.findLegajoIdsByFiltro(filtro);
        return repository.findTop1000ByAnhoAndMesAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes, legajos).stream()
                .filter(anotador -> anotador.getAutorizado() == 1 || anotador.getRechazado() == 1)
                .collect(Collectors.toList());
    }

    @Override
    public List<Anotador> findRevisadosByFacultad(Integer facultadId, Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes, facultadId).stream()
                .filter(anotador -> anotador.getAutorizado() == 1 || anotador.getRechazado() == 1)
                .collect(Collectors.toList());
    }

    @Override
    public Anotador findByAnotadorId(Long anotadorId) {
        return repository.findByAnotadorId(anotadorId).orElseThrow(() -> new AnotadorException(anotadorId));
    }

    @Override
    public Anotador add(Anotador anotador) {
        if (anotador.getIpVisado() == null) {
            anotador.setIpVisado("");
        }
        if (anotador.getRespuesta() == null) {
            anotador.setRespuesta("");
        }
        return repository.save(anotador);
    }

    @Override
    public Anotador visar(Long anotadorId, boolean autorizado, String respuesta, String ip) {
        Anotador anotador = findByAnotadorId(anotadorId);
        anotador.setRespuesta(respuesta);
        anotador.setAutorizado(autorizado ? (byte) 1 : (byte) 0);
        anotador.setRechazado(autorizado ? (byte) 0 : (byte) 1);
        anotador.setVisado((byte) 1);
        anotador.setIpVisado(ip == null ? "" : ip);
        return repository.save(anotador);
    }

    @Override
    public Anotador update(Anotador newAnotador, Long anotadorId) {
        return repository.findByAnotadorId(anotadorId).map(anotador -> {
            Anotador actualizado = Anotador.builder()
                    .anotadorId(anotadorId)
                    .legajoId(newAnotador.getLegajoId())
                    .anho(newAnotador.getAnho())
                    .mes(newAnotador.getMes())
                    .facultadId(newAnotador.getFacultadId())
                    .anotacion(newAnotador.getAnotacion())
                    .visado(newAnotador.getVisado())
                    .ipVisado(newAnotador.getIpVisado())
                    .user(newAnotador.getUser())
                    .respuesta(newAnotador.getRespuesta())
                    .autorizado(newAnotador.getAutorizado())
                    .rechazado(newAnotador.getRechazado())
                    .rectorado(newAnotador.getRectorado())
                    .transferido(newAnotador.getTransferido())
                    .persona(newAnotador.getPersona())
                    .facultad(newAnotador.getFacultad())
                    .created(anotador.getCreated())
                    .build();
            return repository.save(actualizado);
        }).orElseThrow(() -> new AnotadorException(anotadorId));
    }
}
