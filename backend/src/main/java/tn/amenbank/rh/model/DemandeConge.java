package tn.amenbank.rh.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeConge {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Employe employe;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TypeConge type;
    @Column(nullable = false)
    private LocalDate dateDebut;
    @Column(nullable = false)
    private LocalDate dateFin;
    /** Nombre de jours ouvrés (week-ends et jours fériés exclus). */
    private double nbJours;
    private String motif;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    @Builder.Default
    private StatutConge statut = StatutConge.EN_ATTENTE;
    private String commentaireValidateur;
    @ManyToOne(fetch = FetchType.EAGER)
    private Employe validateur;
    @Builder.Default
    private LocalDateTime dateDemande = LocalDateTime.now();
    private LocalDateTime dateDecision;
}
