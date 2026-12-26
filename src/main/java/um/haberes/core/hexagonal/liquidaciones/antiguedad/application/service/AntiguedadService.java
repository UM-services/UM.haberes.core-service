package um.haberes.core.hexagonal.liquidaciones.antiguedad.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.application.exception.AntiguedadException;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.application.exception.AntiguedadPeriodoException;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadLimite;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadPeriodo;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadView;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.PersonaAntiguedad;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.CalculateAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.CreateAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadLastByPeriodoLessUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadLastByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadesByLegajoIdsUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetIndiceAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.UpdateAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadLimiteRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadPersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out.AntiguedadRepository;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
public class AntiguedadService implements GetAntiguedadByLegajoUseCase, GetAntiguedadByUniqueUseCase,
        GetAntiguedadByPeriodoUseCase, GetAntiguedadLastByUniqueUseCase, GetAntiguedadLastByPeriodoLessUseCase,
        CreateAntiguedadUseCase, UpdateAntiguedadUseCase, CalculateAntiguedadUseCase,
        GetIndiceAntiguedadUseCase, GetAntiguedadesByLegajoIdsUseCase {

    private final AntiguedadRepository repository;
    private final AntiguedadPeriodoRepository antiguedadPeriodoRepository;
    private final AntiguedadLimiteRepository antiguedadLimiteRepository;
    private final AntiguedadPersonaGateway personaGateway;

    @Override
    public List<Antiguedad> findAllByPeriodo(Integer anho, Integer mes, Integer limit) {
        return repository.findAllByAnhoAndMes(anho, mes, limit);
    }

    @Override
    public Antiguedad findByUnique(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes)
                .orElseThrow(() -> new AntiguedadException(legajoId, anho, mes));
    }

    @Override
    public Optional<Antiguedad> findOptional(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }

    @Override
    public AntiguedadPeriodo findLastByUnique(Long legajoId, Integer anho, Integer mes) {
        return antiguedadPeriodoRepository
                .findTopByLegajoIdAndPeriodoLessThanEqualOrderByPeriodoDesc(legajoId, anho * 100L + mes)
                .orElseThrow(() -> new AntiguedadPeriodoException(legajoId, anho, mes));
    }

    @Override
    public AntiguedadPeriodo findLastByPeriodoLess(Long legajoId, Integer anho, Integer mes) {
        return antiguedadPeriodoRepository
                .findTopByLegajoIdAndPeriodoLessThanOrderByPeriodoDesc(legajoId, anho * 100L + mes)
                .orElseThrow(() -> new AntiguedadPeriodoException(legajoId, anho, mes));
    }

    @Override
    public Antiguedad add(Antiguedad antiguedad) {
        return repository.save(antiguedad);
    }

    @Override
    public Antiguedad update(Antiguedad newAntiguedad, Long antiguedadId) {
        return repository.findByAntiguedadId(antiguedadId).map(antiguedad -> {
            antiguedad.setLegajoId(newAntiguedad.getLegajoId());
            antiguedad.setAnho(newAntiguedad.getAnho());
            antiguedad.setMes(newAntiguedad.getMes());
            antiguedad.setMesesDocentes(newAntiguedad.getMesesDocentes());
            antiguedad.setMesesAdministrativos(newAntiguedad.getMesesAdministrativos());
            antiguedad.setMesesEtec(newAntiguedad.getMesesEtec());
            antiguedad.setPersona(newAntiguedad.getPersona());
            return repository.save(antiguedad);
        }).orElseThrow(() -> new AntiguedadException(antiguedadId));
    }

    @Override
    @Transactional
    public List<Antiguedad> saveAll(List<Antiguedad> antiguedades) {
        return repository.saveAll(antiguedades);
    }

    @Override
    @Transactional
    public void calculate(Long legajoId, Integer anho, Integer mes) {
        PersonaAntiguedad persona = personaGateway.findByLegajoId(legajoId).orElseThrow();
        Periodo ingresoDocente = null;
        Periodo ingresoAdministrativo = null;
        Periodo ingresoEtec = null;
        int mesesDocentes = 0;
        int mesesAdministrativos = 0;
        int mesesEtec = 0;
        if (persona.getAltaDocente() != null) {
            OffsetDateTime alta = persona.getAltaDocente().plusHours(3);
            ingresoDocente = Periodo.builder().anho(alta.getYear()).mes(alta.getMonthValue()).build();
            mesesDocentes = persona.getAjusteDocente()
                    + Periodo.diffMonth(ingresoDocente, Periodo.builder().anho(anho).mes(mes).build());
        }
        if (persona.getAltaAdministrativa() != null) {
            OffsetDateTime alta = persona.getAltaAdministrativa().plusHours(3);
            ingresoAdministrativo = Periodo.builder().anho(alta.getYear()).mes(alta.getMonthValue()).build();
            mesesAdministrativos = persona.getAjusteAdministrativo()
                    + Periodo.diffMonth(ingresoAdministrativo, Periodo.builder().anho(anho).mes(mes).build());
        }
        if (persona.getAltaEtec() != null) {
            OffsetDateTime alta = persona.getAltaEtec().plusHours(3);
            ingresoEtec = Periodo.builder().anho(alta.getYear()).mes(alta.getMonthValue()).build();
            mesesEtec = Periodo.diffMonth(ingresoEtec, Periodo.builder().anho(anho).mes(mes).build());
        }
        Long antiguedadId = null;
        try {
            Antiguedad antiguedad = this.findByUnique(legajoId, anho, mes);
            antiguedadId = antiguedad.getAntiguedadId();
        } catch (AntiguedadException e) {
        }
        Antiguedad antiguedad = Antiguedad.builder()
                .antiguedadId(antiguedadId).legajoId(legajoId).anho(anho).mes(mes)
                .mesesDocentes(mesesDocentes).mesesAdministrativos(mesesAdministrativos)
                .mesesEtec(mesesEtec).persona(null).build();
        if (antiguedadId == null) {
            this.add(antiguedad);
        } else {
            this.update(antiguedad, antiguedadId);
        }
    }

    @Override
    public List<BigDecimal> indiceAntiguedad(Long legajoId, Integer anho, Integer mes) {
        Antiguedad antiguedad = null;
        try {
            antiguedad = this.findByUnique(legajoId, anho, mes);
        } catch (AntiguedadException e) {
            this.calculate(legajoId, anho, mes);
            antiguedad = this.findByUnique(legajoId, anho, mes);
        }
        int mesesDocentes = antiguedad.getMesesDocentes();
        int mesesAdministrativos = antiguedad.getMesesAdministrativos();
        AntiguedadLimite antiguedadLimite = antiguedadLimiteRepository.findByMeses(mesesDocentes)
                .orElseGet(AntiguedadLimite::new);
        int anhosAntiguedad = mesesAdministrativos / 12;
        if (anhosAntiguedad > 30) {
            anhosAntiguedad = 30;
        }
        List<BigDecimal> values = new ArrayList<>();
        values.add(new BigDecimal(antiguedadLimite.getPorcentaje()).setScale(2, RoundingMode.HALF_UP)
                .divide(new BigDecimal(100), RoundingMode.HALF_UP));
        values.add(new BigDecimal(anhosAntiguedad));
        return values;
    }

    @Override
    public AntiguedadView porLegajo(Long legajoId, Integer anho, Integer mes) {
        Antiguedad antiguedad;
        try {
            antiguedad = this.findByUnique(legajoId, anho, mes);
        } catch (AntiguedadException e) {
            return new AntiguedadView(null, null, null, null, null);
        }
        BigDecimal indiceDocente = null;
        BigDecimal indiceAdministrativo = null;
        List<BigDecimal> indices = this.indiceAntiguedad(legajoId, anho, mes);
        if (indices != null && indices.size() > 0) {
            indiceDocente = indices.get(0);
        }
        if (indices != null && indices.size() > 1) {
            indiceAdministrativo = indices.get(1);
        }
        return new AntiguedadView(antiguedad.getMesesDocentes(), antiguedad.getMesesAdministrativos(),
                antiguedad.getMesesEtec(), indiceDocente, indiceAdministrativo);
    }

    @Override
    public List<Antiguedad> findByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
}
