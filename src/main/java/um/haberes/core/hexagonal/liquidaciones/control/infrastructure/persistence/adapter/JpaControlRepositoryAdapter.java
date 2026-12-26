package um.haberes.core.hexagonal.liquidaciones.control.infrastructure.persistence.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.ModoLiquidacionControl;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.out.ControlRepository;
import um.haberes.core.hexagonal.liquidaciones.control.infrastructure.persistence.entity.ControlEntity;
import um.haberes.core.hexagonal.liquidaciones.control.infrastructure.persistence.repository.JpaControlRepository;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.in.GetModoLiquidacionUseCase;

@Component
@RequiredArgsConstructor
public class JpaControlRepositoryAdapter implements ControlRepository {
    private final JpaControlRepository repository;
    private final GetModoLiquidacionUseCase modoLiquidacionUseCase;

    @Override
    public Optional<Control> findByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findByAnhoAndMes(anho, mes).map(this::toDomain);
    }

    @Override
    public Optional<Control> findByControlId(Long controlId) {
        return repository.findByControlId(controlId).map(this::toDomain);
    }

    @Override
    public Control save(Control control) {
        var saved = repository.save(toEntity(control));
        return toDomain(saved, control.getModoLiquidacion());
    }

    private ControlEntity toEntity(Control c) {
        if (c == null) return null;
        ControlEntity e = new ControlEntity();
        e.setControlId(c.getControlId());
        e.setAnho(c.getAnho());
        e.setMes(c.getMes());
        e.setFechaDesde(c.getFechaDesde());
        e.setFechaHasta(c.getFechaHasta());
        e.setFechaPago(c.getFechaPago());
        e.setAporteJubilatorio(c.getAporteJubilatorio());
        e.setDepositoBanco(c.getDepositoBanco());
        e.setFechaDeposito(c.getFechaDeposito());
        e.setDoctorado(c.getDoctorado());
        e.setMaestria(c.getMaestria());
        e.setEspecializacion(c.getEspecializacion());
        e.setFamiliaNumerosa(c.getFamiliaNumerosa());
        e.setEscuelaPrimaria(c.getEscuelaPrimaria());
        e.setEscuelaSecundaria(c.getEscuelaSecundaria());
        e.setEscuelaPrimariaNumerosa(c.getEscuelaPrimariaNumerosa());
        e.setEscuelaSecundariaNumerosa(c.getEscuelaSecundariaNumerosa());
        e.setPrenatal(c.getPrenatal());
        e.setLibre(c.getLibre());
        e.setAyudaEscolar(c.getAyudaEscolar());
        e.setMatrimonio(c.getMatrimonio());
        e.setNacimiento(c.getNacimiento());
        e.setFuncionDireccion(c.getFuncionDireccion());
        e.setMayorResponsabilidadPatrimonial(c.getMayorResponsabilidadPatrimonial());
        e.setPolimedb(c.getPolimedb());
        e.setPolimedo(c.getPolimedo());
        e.setMontoeci(c.getMontoeci());
        e.setValampo(c.getValampo());
        e.setJubilaem(c.getJubilaem());
        e.setInssjpem(c.getInssjpem());
        e.setOsociaem(c.getOsociaem());
        e.setJubilpat(c.getJubilpat());
        e.setInssjpat(c.getInssjpat());
        e.setOsocipat(c.getOsocipat());
        e.setAnsalpat(c.getAnsalpat());
        e.setSalfapat(c.getSalfapat());
        e.setMinimoAporte(c.getMinimoAporte());
        e.setMaximoAporte(c.getMaximoAporte());
        e.setMincontr(c.getMincontr());
        e.setMaximo1sijp(c.getMaximo1sijp());
        e.setMaximo2sijp(c.getMaximo2sijp());
        e.setMaximo3sijp(c.getMaximo3sijp());
        e.setMaximo4sijp(c.getMaximo4sijp());
        e.setMaximo5sijp(c.getMaximo5sijp());
        e.setEstadoDocenteTitular(c.getEstadoDocenteTitular());
        e.setEstadoDocenteAdjunto(c.getEstadoDocenteAdjunto());
        e.setEstadoDocenteAuxiliar(c.getEstadoDocenteAuxiliar());
        e.setAdicionalHoraCargoClase(c.getAdicionalHoraCargoClase());
        e.setModoLiquidacionId(c.getModoLiquidacionId());
        return e;
    }

    private Control toDomain(ControlEntity e) {
        if (e == null) return null;
        var modo = e.getModoLiquidacionId() == null ? null
                : modoLiquidacionUseCase.findOptionalById(e.getModoLiquidacionId()).orElse(null);
        ModoLiquidacionControl nested = modo == null ? null : ModoLiquidacionControl.builder()
                .modoLiquidacionId(modo.getModoLiquidacionId()).descripcion(modo.getDescripcion())
                .created(modo.getCreated()).updated(modo.getUpdated()).build();
        return toDomain(e, nested);
    }

    private Control toDomain(ControlEntity e, ModoLiquidacionControl nested) {
        if (e == null) return null;
        return Control.builder()
                        .controlId(e.getControlId())
                        .anho(e.getAnho())
                        .mes(e.getMes())
                        .fechaDesde(e.getFechaDesde())
                        .fechaHasta(e.getFechaHasta())
                        .fechaPago(e.getFechaPago())
                        .aporteJubilatorio(e.getAporteJubilatorio())
                        .depositoBanco(e.getDepositoBanco())
                        .fechaDeposito(e.getFechaDeposito())
                        .doctorado(e.getDoctorado())
                        .maestria(e.getMaestria())
                        .especializacion(e.getEspecializacion())
                        .familiaNumerosa(e.getFamiliaNumerosa())
                        .escuelaPrimaria(e.getEscuelaPrimaria())
                        .escuelaSecundaria(e.getEscuelaSecundaria())
                        .escuelaPrimariaNumerosa(e.getEscuelaPrimariaNumerosa())
                        .escuelaSecundariaNumerosa(e.getEscuelaSecundariaNumerosa())
                        .prenatal(e.getPrenatal())
                        .libre(e.getLibre())
                        .ayudaEscolar(e.getAyudaEscolar())
                        .matrimonio(e.getMatrimonio())
                        .nacimiento(e.getNacimiento())
                        .funcionDireccion(e.getFuncionDireccion())
                        .mayorResponsabilidadPatrimonial(e.getMayorResponsabilidadPatrimonial())
                        .polimedb(e.getPolimedb())
                        .polimedo(e.getPolimedo())
                        .montoeci(e.getMontoeci())
                        .valampo(e.getValampo())
                        .jubilaem(e.getJubilaem())
                        .inssjpem(e.getInssjpem())
                        .osociaem(e.getOsociaem())
                        .jubilpat(e.getJubilpat())
                        .inssjpat(e.getInssjpat())
                        .osocipat(e.getOsocipat())
                        .ansalpat(e.getAnsalpat())
                        .salfapat(e.getSalfapat())
                        .minimoAporte(e.getMinimoAporte())
                        .maximoAporte(e.getMaximoAporte())
                        .mincontr(e.getMincontr())
                        .maximo1sijp(e.getMaximo1sijp())
                        .maximo2sijp(e.getMaximo2sijp())
                        .maximo3sijp(e.getMaximo3sijp())
                        .maximo4sijp(e.getMaximo4sijp())
                        .maximo5sijp(e.getMaximo5sijp())
                        .estadoDocenteTitular(e.getEstadoDocenteTitular())
                        .estadoDocenteAdjunto(e.getEstadoDocenteAdjunto())
                        .estadoDocenteAuxiliar(e.getEstadoDocenteAuxiliar())
                        .adicionalHoraCargoClase(e.getAdicionalHoraCargoClase())
                        .modoLiquidacionId(e.getModoLiquidacionId())
                .modoLiquidacion(nested)
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
