package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** Contenido binario del archivo de acreditación. Se escribe una vez y no se actualiza. */
@Entity
@Table(name = "acreditacion_archivo_contenido")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "contenido")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArchivoAcreditacionContenidoEntity {

    @Id
    @Column(name = "job_id", length = 36)
    private String jobId;

    @Column(name = "nombre_archivo", length = 120, nullable = false)
    private String nombreArchivo;

    @Lob
    @Column(nullable = false)
    private byte[] contenido;

    @Column(name = "hash_sha256", length = 64, nullable = false)
    private String hashSha256;

    @CreatedDate
    @Column(name = "created", nullable = false, updatable = false)
    private LocalDateTime created;
}
