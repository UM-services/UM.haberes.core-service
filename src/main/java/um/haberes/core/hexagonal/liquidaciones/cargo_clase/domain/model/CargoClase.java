package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoClase {
    private Long cargoClaseId;
    @Builder.Default
    private String nombre = "";
    private Integer claseId;
    private Clase clase;
    private LocalDateTime created;
    private LocalDateTime updated;
}
