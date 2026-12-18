package tn.amenbank.rh.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Absence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Employe employe;
    @Column(nullable = false)
    private LocalDate date;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TypeAbsence type;
    private boolean justifiee;
    private String motif;
    /** Durée en heures (ex. 8 = journée complète, 1.5 = retard). */
    @Builder.Default
    private double dureeHeures = 8;
}
