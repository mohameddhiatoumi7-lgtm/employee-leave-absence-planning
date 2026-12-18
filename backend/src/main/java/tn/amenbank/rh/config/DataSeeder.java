package tn.amenbank.rh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.amenbank.rh.model.*;
import tn.amenbank.rh.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Données de démonstration (désactivables avec app.seed-demo-data=false). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final EmployeRepository employes;
    private final DepartementRepository deps;
    private final JourFerieRepository feries;
    private final DemandeCongeRepository conges;
    private final AbsenceRepository absences;
    private final PlanningRepository planning;
    private final PasswordEncoder encoder;
    private final boolean seed;

    public DataSeeder(EmployeRepository employes, DepartementRepository deps, JourFerieRepository feries,
                      DemandeCongeRepository conges, AbsenceRepository absences, PlanningRepository planning,
                      PasswordEncoder encoder, @Value("${app.seed-demo-data}") boolean seed) {
        this.employes = employes; this.deps = deps; this.feries = feries; this.conges = conges;
        this.absences = absences; this.planning = planning; this.encoder = encoder; this.seed = seed;
    }

    @Override
    public void run(String... args) {
        if (!seed || employes.count() > 0) return;
        int an = LocalDate.now().getYear();
        // Jours fériés tunisiens à date fixe (les fêtes religieuses sont à saisir chaque année par la RH)
        for (int y = an; y <= an + 1; y++) {
            ferie(y, 1, 1, "Jour de l'an"); ferie(y, 1, 14, "Fête de la Révolution et de la Jeunesse");
            ferie(y, 3, 20, "Fête de l'Indépendance"); ferie(y, 4, 9, "Journée des Martyrs");
            ferie(y, 5, 1, "Fête du Travail"); ferie(y, 7, 25, "Fête de la République");
            ferie(y, 8, 13, "Fête de la Femme"); ferie(y, 10, 15, "Fête de l'Évacuation");
            ferie(y, 12, 17, "Fête de la Révolution");
        }
        Departement dsi = deps.save(Departement.builder().nom("Direction des Systèmes d'Information").build());
        Departement ag = deps.save(Departement.builder().nom("Agence Tunis Centre").build());
        Departement rhDep = deps.save(Departement.builder().nom("Ressources Humaines").build());

        Employe admin = emp("A001", "Ben Salah", "Karim", "admin@amenbank.tn", "Administrateur", Role.ADMIN, rhDep, null);
        Employe rh = emp("R001", "Trabelsi", "Sonia", "rh@amenbank.tn", "Responsable RH", Role.RH, rhDep, null);
        Employe m1 = emp("M001", "Mansouri", "Ahmed", "manager.dsi@amenbank.tn", "Chef de service IT", Role.MANAGER, dsi, null);
        Employe m2 = emp("M002", "Gharbi", "Leila", "manager.agence@amenbank.tn", "Directrice d'agence", Role.MANAGER, ag, null);
        Employe e1 = emp("E001", "Jlassi", "Mohamed", "mohamed.jlassi@amenbank.tn", "Développeur", Role.EMPLOYE, dsi, m1);
        Employe e2 = emp("E002", "Ben Ammar", "Ines", "ines.benammar@amenbank.tn", "Analyste", Role.EMPLOYE, dsi, m1);
        Employe e3 = emp("E003", "Khelifi", "Yassine", "yassine.khelifi@amenbank.tn", "Chargé de clientèle", Role.EMPLOYE, ag, m2);
        Employe e4 = emp("E004", "Chaabane", "Rim", "rim.chaabane@amenbank.tn", "Caissière", Role.EMPLOYE, ag, m2);
        e2.setSoldeConges(18); employes.save(e2);

        LocalDate lundi = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        conges.save(DemandeConge.builder().employe(e1).type(TypeConge.ANNUEL).dateDebut(lundi.plusWeeks(2))
                .dateFin(lundi.plusWeeks(2).plusDays(4)).nbJours(5).motif("Vacances en famille").build());
        conges.save(DemandeConge.builder().employe(e3).type(TypeConge.ANNUEL).dateDebut(lundi.plusWeeks(3))
                .dateFin(lundi.plusWeeks(3).plusDays(2)).nbJours(3).motif("Voyage").build());
        conges.save(DemandeConge.builder().employe(e2).type(TypeConge.MALADIE).dateDebut(lundi.plusDays(1))
                .dateFin(lundi.plusDays(2)).nbJours(2).motif("Certificat médical").statut(StatutConge.APPROUVEE)
                .validateur(m1).dateDecision(LocalDateTime.now()).build());
        absences.save(Absence.builder().employe(e4).date(lundi).type(TypeAbsence.RETARD).dureeHeures(1.5).justifiee(false).motif("Retard transport").build());
        absences.save(Absence.builder().employe(e1).date(lundi.minusDays(10)).type(TypeAbsence.FORMATION).justifiee(true).motif("Formation Spring").build());

        Employe[] equipe = {e1, e2, e3, e4};
        Shift[] rotation = {Shift.JOURNEE, Shift.MATIN, Shift.APRES_MIDI, Shift.TELETRAVAIL, Shift.JOURNEE};
        for (int i = 0; i < equipe.length; i++)
            for (int d = 0; d < 10; d++) {
                LocalDate jour = lundi.plusDays(d + (d >= 5 ? 2 : 0));
                planning.save(PlanningEntry.builder().employe(equipe[i]).date(jour).shift(rotation[(i + d) % 5]).build());
            }
    }

    private Employe emp(String mat, String nom, String prenom, String email, String poste, Role role, Departement d, Employe mgr) {
        return employes.save(Employe.builder().matricule(mat).nom(nom).prenom(prenom).email(email).poste(poste)
                .role(role).departement(d).manager(mgr).motDePasse(encoder.encode("Amen@2025")).build());
    }

    private void ferie(int y, int m, int d, String l) {
        feries.save(JourFerie.builder().date(LocalDate.of(y, m, d)).libelle(l).build());
    }
}
