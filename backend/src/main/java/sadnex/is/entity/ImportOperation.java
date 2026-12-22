package sadnex.is.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "import_operation", indexes = @Index(name = "import_operation_user_idx", columnList = "user_id"))
@Getter
@Setter
public class ImportOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ImportStatus status;

    @Column(name = "file_name", columnDefinition = "TEXT")
    private String fileName;

    @NotNull
    @Column(name = "started_at", updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startedAt;

    @Column(name = "finished_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant finishedAt;

    @Min(0)
    @Column(name = "added_count")
    private Integer addedCount;

    @Column(name = "error", columnDefinition = "TEXT")
    private String error;

    @Column(name = "file_key", columnDefinition = "TEXT")
    private String fileKey;
}
