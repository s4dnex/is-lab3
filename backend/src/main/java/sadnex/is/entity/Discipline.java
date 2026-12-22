package sadnex.is.entity;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Cacheable
@Table(name = "discipline", indexes = @Index(name = "discipline_name_idx", columnList = "name"))
@Getter
@Setter
public class Discipline implements Owned {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id", updatable = false)
    private User owner;

    @NotBlank
    @Column(name = "name", columnDefinition = "TEXT",
            check = @CheckConstraint(constraint = "btrim(name) <> ''"))
    private String name;

    @Column(name = "self_study_hours", nullable = false)
    private long selfStudyHours;

    @Column(name = "labs_count")
    private Long labsCount;

    @OneToMany(mappedBy = "discipline", cascade = CascadeType.REMOVE)
    @Setter(AccessLevel.NONE)
    private List<LabWork> labWorks = new ArrayList<>();
}
