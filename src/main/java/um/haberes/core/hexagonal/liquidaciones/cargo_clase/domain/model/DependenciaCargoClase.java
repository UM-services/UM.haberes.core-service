package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class DependenciaCargoClase {
    private Integer dependenciaId;
    private String nombre;
    private String acronimo;
    private Integer facultadId;
    private Integer geograficaId;
    private LocalDateTime created;
    private LocalDateTime updated;

    public String getSedeKey() {
        return String.valueOf(facultadId) + "." + geograficaId;
    }
}
