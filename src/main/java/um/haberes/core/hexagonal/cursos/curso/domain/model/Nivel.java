package um.haberes.core.hexagonal.cursos.curso.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Nivel {
    private Integer nivelId;
    @Builder.Default
    private String nombre = "";
    private LocalDateTime created;
    private LocalDateTime updated;

    public Nivel(Integer nivelId, String nombre) {
        this.nivelId = nivelId;
        this.nombre = nombre;
    }
}
