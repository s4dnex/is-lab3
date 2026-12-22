package sadnex.is.entity;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Cacheable
@Table(name = "person", indexes = @Index(name = "person_passport_id_idx", columnList = "passport_id"))
@Getter
@Setter
public class Person implements Owned {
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

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "eye_color")
    private Color eyeColor;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "hair_color")
    private Color hairColor;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    @NotNull
    @Column(name = "birthday")
    private LocalDate birthday;

    @Min(1)
    @Column(name = "weight", nullable = false)
    private int weight;

    @Column(name = "passport_id", columnDefinition = "TEXT")
    private String passportID;

    @OneToMany(mappedBy = "author", cascade = CascadeType.REMOVE)
    @Setter(AccessLevel.NONE)
    private List<LabWork> labWorks = new ArrayList<>();
}
