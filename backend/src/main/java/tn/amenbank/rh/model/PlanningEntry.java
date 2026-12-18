package tn.amenbank.rh.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"employe_id", "date"}))
public class PlanningEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Employe employe;
    @Column(nullable = false)
    private LocalDate date;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Shift shift;
    private String note;
}
