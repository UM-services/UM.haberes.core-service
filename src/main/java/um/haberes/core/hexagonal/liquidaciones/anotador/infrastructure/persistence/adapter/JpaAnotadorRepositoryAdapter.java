package um.haberes.core.hexagonal.liquidaciones.anotador.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.model.Anotador;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.ports.out.AnotadorRepository;
import um.haberes.core.hexagonal.liquidaciones.anotador.infrastructure.persistence.entity.AnotadorEntity;
import um.haberes.core.hexagonal.liquidaciones.anotador.infrastructure.persistence.repository.JpaAnotadorRepository;

@Component
@RequiredArgsConstructor
public class JpaAnotadorRepositoryAdapter implements AnotadorRepository {
    private final JpaAnotadorRepository repository;

    @Override public List<Anotador> findAllByLegajoIdOrderByAnotadorIdDesc(Long legajoId) {
        return repository.findAllByLegajoIdOrderByAnotadorIdDesc(legajoId).stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado) {
        return repository.findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes, autorizado, rechazado)
                .stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado, List<Long> legajos) {
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, autorizado, rechazado, legajos).stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Byte autorizado, Byte rechazado, Integer facultadId) {
        return repository.findTop1000ByAnhoAndMesAndAutorizadoAndRechazadoAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
                anho, mes, autorizado, rechazado, facultadId).stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findTop1000ByAnhoAndMesOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes) {
        return repository.findTop1000ByAnhoAndMesOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes)
                .stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findTop1000ByAnhoAndMesAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, List<Long> legajos) {
        return repository.findTop1000ByAnhoAndMesAndLegajoIdInOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes, legajos)
                .stream().map(this::toDomain).toList();
    }
    @Override public List<Anotador> findTop1000ByAnhoAndMesAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(
            Integer anho, Integer mes, Integer facultadId) {
        return repository.findTop1000ByAnhoAndMesAndFacultadIdOrderByPersonaApellidoAscPersonaNombreAsc(anho, mes, facultadId)
                .stream().map(this::toDomain).toList();
    }
    @Override public Optional<Anotador> findByAnotadorId(Long anotadorId) {
        return repository.findByAnotadorId(anotadorId).map(this::toDomain);
    }
    @Override public Anotador save(Anotador anotador) {
        return toDomain(repository.save(toEntity(anotador)));
    }

    private Anotador toDomain(AnotadorEntity e) {
        if (e == null) return null;
        return Anotador.builder()
                .anotadorId(e.getAnotadorId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .facultadId(e.getFacultadId()).anotacion(e.getAnotacion()).visado(e.getVisado())
                .ipVisado(e.getIpVisado()).user(e.getUser()).respuesta(e.getRespuesta())
                .autorizado(e.getAutorizado()).rechazado(e.getRechazado()).rectorado(e.getRectorado())
                .transferido(e.getTransferido()).persona(e.getPersona()).facultad(e.getFacultad())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
    private AnotadorEntity toEntity(Anotador d) {
        if (d == null) return null;
        AnotadorEntity e = new AnotadorEntity();
        e.setAnotadorId(d.getAnotadorId());
        e.setLegajoId(d.getLegajoId());
        e.setAnho(d.getAnho());
        e.setMes(d.getMes());
        e.setFacultadId(d.getFacultadId());
        e.setAnotacion(d.getAnotacion());
        e.setVisado(d.getVisado());
        e.setIpVisado(d.getIpVisado());
        e.setUser(d.getUser());
        e.setRespuesta(d.getRespuesta());
        e.setAutorizado(d.getAutorizado());
        e.setRechazado(d.getRechazado());
        e.setRectorado(d.getRectorado());
        e.setTransferido(d.getTransferido());
        e.setPersona((um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity) d.getPersona());
        e.setFacultad((um.haberes.core.hexagonal.facultad.infrastructure.persistence.entity.FacultadEntity) d.getFacultad());
        return e;
    }
}
