package sadnex.is.entity;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Cacheable
@Table(name = "coordinates")
@Getter
@Setter
public class Coordinates implements Owned {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id", updatable = false)
    private User owner;

    @NotNull
    @Min(-248)
    @Column(name = "x")
    private Long x;

    @Max(63)
    @Column(name = "y", nullable = false)
    private int y;

    @OneToMany(mappedBy = "coordinates", cascade = CascadeType.REMOVE)
    @Setter(AccessLevel.NONE)
    private List<LabWork> labWorks = new ArrayList<>();
}
