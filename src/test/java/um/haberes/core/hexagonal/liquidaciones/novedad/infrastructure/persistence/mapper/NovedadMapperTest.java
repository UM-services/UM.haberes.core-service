package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;

import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadEntity;

import static org.assertj.core.api.Assertions.assertThat;

class NovedadMapperTest {

    private final NovedadMapper mapper = new NovedadMapper(null, null, null);

    @Test
    void observacionesNullSePersistenComoCadenaVacia() {
        Novedad novedad = Novedad.builder()
                .legajoId(1001L)
                .anho(2026)
                .mes(11)
                .codigoId(16)
                .observaciones(null)
                .build();

        NovedadEntity entity = mapper.toEntity(novedad);

        assertThat(entity.getObservaciones()).isEmpty();
    }
}
