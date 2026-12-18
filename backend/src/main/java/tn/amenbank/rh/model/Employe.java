package tn.amenbank.rh.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Employe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String matricule;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String prenom;
    @Column(nullable = false, unique = true)
    private String email;
    @JsonIgnore
    @Column(nullable = false)
    private String motDePasse;
    private String poste;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    @ManyToOne(fetch = FetchType.EAGER)
    private Departement departement;
    @ManyToOne(fetch = FetchType.EAGER) @JsonIgnore
    private Employe manager;
    /** Solde annuel de congés payés restant (en jours ouvrés). */
    @Builder.Default
    private double soldeConges = 30;
    @Builder.Default
    private boolean actif = true;
}
