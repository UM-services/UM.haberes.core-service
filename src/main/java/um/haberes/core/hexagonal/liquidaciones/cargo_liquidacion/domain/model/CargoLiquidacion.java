package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CargoLiquidacion {

    private Long cargoLiquidacionId;

    private Long legajoId;

    private Integer anho;

    private Integer mes;

    private Integer dependenciaId;

    private OffsetDateTime fechaDesde;

    private OffsetDateTime fechaHasta;

    private Integer categoriaId;

    @Builder.Default
    private String categoriaNombre = "";

    @Builder.Default
    private BigDecimal categoriaBasico = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal estadoDocente = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal horasJornada = BigDecimal.ZERO;

    @Builder.Default
    private int jornada = 0;

    @Builder.Default
    private int presentismo = 0;

    private String situacion;

    private PersonaResumen persona;

    private DependenciaDatos dependencia;

    private CategoriaLiquidacion categoria;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DependenciaDatos {
        private Integer dependenciaId;
        @Builder.Default
        private String nombre = "";
        @Builder.Default
        private String acronimo = "";
        private Integer facultadId;
        private Integer geograficaId;
        private FacultadDatos facultad;
        private GeograficaDatos geografica;

        public String getSedeKey() {
            return String.valueOf(facultadId) + "." + geograficaId;
        }
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FacultadDatos {
        private Integer facultadId;
        private String nombre;
        private String reducido;
        private String server;
        private String backendServer;
        private Integer backendPort;
        private String dbName;
        private String dsn;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeograficaDatos {
        private Integer geograficaId;
        private String nombre;
        private String reducido;
        private BigDecimal desarraigo;
        private Integer geograficaIdReemplazo;
    }
}
