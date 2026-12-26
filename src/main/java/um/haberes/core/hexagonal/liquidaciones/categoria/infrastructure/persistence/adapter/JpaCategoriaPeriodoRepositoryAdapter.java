package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.adapter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.categoria.application.exception.CategoriaPeriodoException;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CategoriaPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.CategoriaEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.CategoriaPeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository.JpaCategoriaByPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository.JpaCategoriaPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository.JpaCategoriaRepository;

@Component
@RequiredArgsConstructor
public class JpaCategoriaPeriodoRepositoryAdapter implements CategoriaPeriodoRepository {
    private final JpaCategoriaPeriodoRepository jpaCategoriaPeriodoRepository;
    private final JpaCategoriaByPeriodoRepository jpaCategoriaByPeriodoRepository;
    private final JpaCategoriaRepository jpaCategoriaRepository;

    @Override
    public void upsert(Categoria categoria, Integer anho, Integer mes) {
        CategoriaPeriodoEntity categoriaPeriodo;
        try {
            categoriaPeriodo = jpaCategoriaPeriodoRepository
                    .findByCategoriaIdAndAnhoAndMes(categoria.getCategoriaId(), anho, mes)
                    .orElseThrow(() -> new CategoriaPeriodoException(categoria.getCategoriaId(), anho, mes));
        } catch (CategoriaPeriodoException e) {
            categoriaPeriodo = new CategoriaPeriodoEntity(null, categoria.getCategoriaId(), anho, mes, "",
                    BigDecimal.ZERO, (byte) 0, (byte) 0, (byte) 0, BigDecimal.ZERO, BigDecimal.ZERO, (byte) 0);
        }
        categoriaPeriodo.setNombre(categoria.getNombre());
        categoriaPeriodo.setBasico(categoria.getBasico());
        categoriaPeriodo.setDocente(categoria.getDocente());
        categoriaPeriodo.setNoDocente(categoria.getNoDocente());
        categoriaPeriodo.setLiquidaPorHora(categoria.getLiquidaPorHora());
        categoriaPeriodo.setEstadoDocente(categoria.getEstadoDocente());
        categoriaPeriodo.setPuntos(categoria.getPuntos());
        categoriaPeriodo.setEtecHoras(categoria.getEtecHoras());
        jpaCategoriaPeriodoRepository.save(categoriaPeriodo);
    }

    @Override
    public void upsertAll(List<Categoria> categorias, Integer anho, Integer mes) {
        Map<String, CategoriaPeriodoEntity> mapPeriodos = new HashMap<>();
        for (CategoriaPeriodoEntity categoriaPeriodo : jpaCategoriaPeriodoRepository.findAllByAnhoAndMes(anho, mes)) {
            mapPeriodos.put(categoriaPeriodoKey(categoriaPeriodo.getCategoriaId(), categoriaPeriodo.getAnho(),
                    categoriaPeriodo.getMes()), categoriaPeriodo);
        }
        List<CategoriaPeriodoEntity> categoriaPeriodos = new ArrayList<>();
        for (Categoria categoria : categorias) {
            Long categoriaPeriodoId = null;
            String key = categoriaPeriodoKey(categoria.getCategoriaId(), anho, mes);
            if (mapPeriodos.containsKey(key)) categoriaPeriodoId = mapPeriodos.get(key).getCategoriaPeriodoId();
            categoriaPeriodos.add(new CategoriaPeriodoEntity(categoriaPeriodoId, categoria.getCategoriaId(), anho, mes,
                    categoria.getNombre(), categoria.getBasico(), categoria.getDocente(), categoria.getNoDocente(),
                    categoria.getLiquidaPorHora(), categoria.getEstadoDocente(), categoria.getPuntos(),
                    categoria.getEtecHoras()));
        }
        jpaCategoriaPeriodoRepository.saveAll(categoriaPeriodos);
    }

    @Override
    public List<Integer> findNoDocenteCategoriaIdsByPeriodo(Integer anho, Integer mes) {
        List<Integer> noDocenteIds = jpaCategoriaRepository
                .findAllByNoDocente((byte) 1, Sort.by("categoriaId").ascending()).stream()
                .map(CategoriaEntity::getCategoriaId).collect(Collectors.toList());
        if (noDocenteIds.isEmpty()) return List.of();
        return jpaCategoriaByPeriodoRepository.findAllByAnhoAndMesAndCategoriaIdIn(anho, mes, noDocenteIds).stream()
                .map(e -> e.getCategoriaId()).distinct().collect(Collectors.toList());
    }

    @Override
    public List<CategoriaPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return jpaCategoriaPeriodoRepository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }

    @Override
    public List<CategoriaPeriodo> findAllByCategoriaIdsAndPeriodo(Set<Integer> categoriaIds, Integer anho, Integer mes) {
        return jpaCategoriaPeriodoRepository.findAllByCategoriaIdInAndAnhoAndMes(categoriaIds, anho, mes).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public CategoriaPeriodo findByUnique(Integer categoriaId, Integer anho, Integer mes) {
        return jpaCategoriaPeriodoRepository.findByCategoriaIdAndAnhoAndMes(categoriaId, anho, mes)
                .map(this::toDomain)
                .orElseThrow(() -> new CategoriaPeriodoException(categoriaId, anho, mes));
    }

    @Override
    public CategoriaPeriodo add(CategoriaPeriodo categoriaPeriodo) {
        return toDomain(jpaCategoriaPeriodoRepository.save(toEntity(categoriaPeriodo, null)));
    }

    @Override
    public CategoriaPeriodo update(CategoriaPeriodo newCategoriaPeriodo, Long categoriaPeriodoId) {
        return jpaCategoriaPeriodoRepository.findByCategoriaPeriodoId(categoriaPeriodoId).map(existing -> {
            var updated = toEntity(newCategoriaPeriodo, categoriaPeriodoId);
            return toDomain(jpaCategoriaPeriodoRepository.save(updated));
        }).orElseThrow(() -> new CategoriaPeriodoException(categoriaPeriodoId));
    }

    @Override
    public List<CategoriaPeriodo> saveAll(List<CategoriaPeriodo> categoriaPeriodos) {
        return jpaCategoriaPeriodoRepository.saveAll(categoriaPeriodos.stream().map(c -> toEntity(c, c.getCategoriaPeriodoId())).toList())
                .stream().map(this::toDomain).toList();
    }

    private String categoriaPeriodoKey(Integer categoriaId, Integer anho, Integer mes) {
        return categoriaId + "." + anho + "." + mes;
    }

    private CategoriaPeriodoEntity toEntity(CategoriaPeriodo d, Long id) {
        if (d == null) return null;
        return new CategoriaPeriodoEntity(id != null ? id : d.getCategoriaPeriodoId(), d.getCategoriaId(), d.getAnho(),
                d.getMes(), d.getNombre(), d.getBasico(), d.getDocente(), d.getNoDocente(), d.getLiquidaPorHora(),
                d.getEstadoDocente(), d.getPuntos(), d.getEtecHoras());
    }

    private CategoriaPeriodo toDomain(CategoriaPeriodoEntity e) {
        if (e == null) return null;
        return CategoriaPeriodo.builder().categoriaPeriodoId(e.getCategoriaPeriodoId()).categoriaId(e.getCategoriaId())
                .anho(e.getAnho()).mes(e.getMes()).nombre(e.getNombre()).basico(e.getBasico()).docente(e.getDocente())
                .noDocente(e.getNoDocente()).liquidaPorHora(e.getLiquidaPorHora()).estadoDocente(e.getEstadoDocente())
                .puntos(e.getPuntos()).etecHoras(e.getEtecHoras()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
