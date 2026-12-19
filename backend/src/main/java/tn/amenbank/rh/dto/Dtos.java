package tn.amenbank.rh.dto;

import jakarta.validation.constraints.*;
import tn.amenbank.rh.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class Dtos {
    private Dtos() {}

    public record LoginRequest(@NotBlank String email, @NotBlank String motDePasse) {}
    public record LoginResponse(String token, EmployeDto employe) {}

    public record RegisterRequest(@NotBlank @Size(max = 100) String nom, @NotBlank @Size(max = 100) String prenom,
                                  @Email @NotBlank String email,
                                  @NotBlank @Size(min = 8, message = "8 caractères minimum") String motDePasse,
                                  @Size(max = 100) String poste, @Size(max = 100) String departement) {}

    public record EmployeDto(Long id, String matricule, String nom, String prenom, String email, String poste,
                             Role role, String departement, Long managerId, String managerNom,
                             double soldeConges, boolean actif) {
        public static EmployeDto of(Employe e) {
            Employe m = e.getManager();
            return new EmployeDto(e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(), e.getEmail(), e.getPoste(),
                    e.getRole(), e.getDepartement() == null ? null : e.getDepartement().getNom(),
                    m == null ? null : m.getId(), m == null ? null : m.getPrenom() + " " + m.getNom(),
                    e.getSoldeConges(), e.isActif());
        }
    }

    public record EmployeRequest(@NotBlank String matricule, @NotBlank String nom, @NotBlank String prenom,
                                 @Email @NotBlank String email, String motDePasse, String poste,
                                 @NotNull Role role, String departement, Long managerId,
                                 @PositiveOrZero Double soldeConges, Boolean actif) {}

    public record CongeRequest(@NotNull TypeConge type, @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin,
                               @Size(max = 500) String motif) {}

    public record DecisionRequest(@Size(max = 500) String commentaire) {}

    public record CongeDto(Long id, Long employeId, String employeNom, String departement, TypeConge type,
                           LocalDate dateDebut, LocalDate dateFin, double nbJours, String motif, StatutConge statut,
                           String commentaireValidateur, String validateurNom,
                           LocalDateTime dateDemande, LocalDateTime dateDecision) {
        public static CongeDto of(DemandeConge d) {
            Employe e = d.getEmploye(), v = d.getValidateur();
            return new CongeDto(d.getId(), e.getId(), e.getPrenom() + " " + e.getNom(),
                    e.getDepartement() == null ? null : e.getDepartement().getNom(), d.getType(), d.getDateDebut(),
                    d.getDateFin(), d.getNbJours(), d.getMotif(), d.getStatut(), d.getCommentaireValidateur(),
                    v == null ? null : v.getPrenom() + " " + v.getNom(), d.getDateDemande(), d.getDateDecision());
        }
    }

    public record AbsenceRequest(@NotNull Long employeId, @NotNull LocalDate date, @NotNull TypeAbsence type,
                                 boolean justifiee, @Size(max = 500) String motif, @Positive Double dureeHeures) {}

    public record AbsenceDto(Long id, Long employeId, String employeNom, LocalDate date, TypeAbsence type,
                             boolean justifiee, String motif, double dureeHeures) {
        public static AbsenceDto of(Absence a) {
            Employe e = a.getEmploye();
            return new AbsenceDto(a.getId(), e.getId(), e.getPrenom() + " " + e.getNom(), a.getDate(), a.getType(),
                    a.isJustifiee(), a.getMotif(), a.getDureeHeures());
        }
    }

    public record PlanningRequest(@NotNull Long employeId, @NotNull LocalDate date, @NotNull Shift shift, String note) {}

    public record PlanningDto(Long id, Long employeId, String employeNom, LocalDate date, Shift shift,
                              String heureDebut, String heureFin, String note) {
        public static PlanningDto of(PlanningEntry p) {
            Employe e = p.getEmploye();
            Shift s = p.getShift();
            return new PlanningDto(p.getId(), e.getId(), e.getPrenom() + " " + e.getNom(), p.getDate(), s,
                    s.getDebut() == null ? null : s.getDebut().toString(),
                    s.getFin() == null ? null : s.getFin().toString(), p.getNote());
        }
    }

    public record JourFerieDto(Long id, LocalDate date, String libelle) {}
    public record JourFerieRequest(@NotNull LocalDate date, @NotBlank String libelle) {}

    public record DashboardDto(long employesActifs, long demandesEnAttente, long absentsAujourdhui,
                               long absencesCeMois, double soldeMoyen, Map<String, Long> congesParType,
                               List<CongeDto> prochainsConges) {}
}
