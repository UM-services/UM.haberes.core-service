package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoSueldo;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoTotal;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalMensual;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.VistasAsientoRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoAporteEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoSueldoEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoTotalEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.TotalMensualEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.TotalSalidaEntity;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaImputadoAporteRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaImputadoSueldoRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaImputadoTotalRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaTotalMensualRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository.JpaTotalSalidaRepository;

@Component
@RequiredArgsConstructor
public class JpaVistasAsientoRepositoryAdapter implements VistasAsientoRepository {
    private final JpaTotalMensualRepository totalMensualRepository;
    private final JpaTotalSalidaRepository totalSalidaRepository;
    private final JpaImputadoSueldoRepository imputadoSueldoRepository;
    private final JpaImputadoAporteRepository imputadoAporteRepository;
    private final JpaImputadoTotalRepository imputadoTotalRepository;

    @Override
    public List<TotalMensual> findAllTotalMensualByPeriodo(Integer anho, Integer mes) {
        return totalMensualRepository.findAllByAnhoAndMes(anho, mes).stream().map(this::totalMensual).toList();
    }
    @Override
    public Optional<TotalMensual> findTotalMensualByUnique(Integer anho, Integer mes, Integer codigoId) {
        return totalMensualRepository.findByAnhoAndMesAndCodigoId(anho, mes, codigoId).map(this::totalMensual);
    }
    @Override
    public Optional<TotalSalida> findTotalSalidaByPeriodo(Integer anho, Integer mes) {
        return totalSalidaRepository.findByAnhoAndMes(anho, mes).map(this::totalSalida);
    }
    @Override
    public List<ImputadoSueldo> findAllImputadoSueldoByPeriodo(Integer anho, Integer mes) {
        return imputadoSueldoRepository.findAllByAnhoAndMes(anho, mes).stream().map(this::imputadoSueldo).toList();
    }
    @Override
    public List<ImputadoAporte> findAllImputadoAporteByPeriodo(Integer anho, Integer mes) {
        return imputadoAporteRepository.findAllByAnhoAndMes(anho, mes).stream().map(this::imputadoAporte).toList();
    }
    @Override
    public Optional<ImputadoTotal> findImputadoTotalByPeriodo(Integer anho, Integer mes) {
        return imputadoTotalRepository.findByAnhoAndMes(anho, mes).map(this::imputadoTotal);
    }
    private TotalMensual totalMensual(TotalMensualEntity e) {
        return TotalMensual.builder().uniqueId(e.getUniqueId()).anho(e.getAnho()).mes(e.getMes())
                .codigoId(e.getCodigoId()).total(e.getTotal()).build();
    }
    private TotalSalida totalSalida(TotalSalidaEntity e) {
        return TotalSalida.builder().uniqueId(e.getUniqueId()).anho(e.getAnho()).mes(e.getMes())
                .totalRemunerativo(e.getTotalRemunerativo()).totalNoRemunerativo(e.getTotalNoRemunerativo())
                .totalDeduccion(e.getTotalDeduccion()).totalNeto(e.getTotalNeto()).build();
    }
    private ImputadoSueldo imputadoSueldo(ImputadoSueldoEntity e) {
        return ImputadoSueldo.builder().uniqueId(e.getUniqueId()).anho(e.getAnho()).mes(e.getMes())
                .cuentaSueldos(e.getCuentaSueldos()).totalImputado(e.getTotalImputado()).build();
    }
    private ImputadoAporte imputadoAporte(ImputadoAporteEntity e) {
        return ImputadoAporte.builder().uniqueId(e.getUniqueId()).anho(e.getAnho()).mes(e.getMes())
                .cuentaAportes(e.getCuentaAportes()).porcentajeImputado(e.getPorcentajeImputado())
                .totalImputado(e.getTotalImputado()).build();
    }
    private ImputadoTotal imputadoTotal(ImputadoTotalEntity e) {
        return ImputadoTotal.builder().uniqueId(e.getUniqueId()).anho(e.getAnho()).mes(e.getMes())
                .total(e.getTotal()).build();
    }
}
