package sadnex.is.entity;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CheckConstraint;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Entity
@Cacheable
@Table(name = "labwork", indexes = @Index(name = "labwork_name_discipline_idx", columnList = "name, discipline_id"))
@Getter
@Setter
public class LabWork implements Owned {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", check = @CheckConstraint(constraint = "id > 0"))
    @Setter(AccessLevel.NONE)
    private Integer id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id", updatable = false)
    private User owner;

    @NotBlank
    @Column(name = "name", columnDefinition = "TEXT",
            check = @CheckConstraint(constraint = "btrim(name) <> ''"))
    private String name;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "coordinates_id")
    private Coordinates coordinates;

    @Column(name = "creation_date", nullable = false, updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    @ColumnDefault("now()")
    @Setter(AccessLevel.NONE)
    private Instant creationDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty")
    private Difficulty difficulty;

    @ManyToOne
    @JoinColumn(name = "discipline_id")
    private Discipline discipline;

    @NotNull
    @Positive
    @Column(name = "minimal_point",
            check = @CheckConstraint(constraint = "minimal_point > 0"))
    private Double minimalPoint;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private Person author;

    @PrePersist
    void assignCreationDate() {
        creationDate = Instant.now();
    }
}
