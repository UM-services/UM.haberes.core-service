package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;
import lombok.AllArgsConstructor; import lombok.Builder; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FacultadNovedadResumen {
    private Integer facultadId; private String nombre; private String reducido; private String server;
    private String backendServer; private Integer backendPort; private String dbName; private String dsn;
}
