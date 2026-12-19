package tn.amenbank.rh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.amenbank.rh.model.JourFerie;
import tn.amenbank.rh.repository.JourFerieRepository;
import java.time.LocalDate;

/**
 * Charge uniquement les jours fériés fixes tunisiens (référentiel, sans compte utilisateur).
 * Aucun employé n'est créé : le premier compte inscrit devient administrateur.
 */
@Component
public class DataSeeder implements CommandLineRunner {
    private final JourFerieRepository feries;
    private final boolean seed;

    public DataSeeder(JourFerieRepository feries, @Value("${app.seed-jours-feries}") boolean seed) {
        this.feries = feries; this.seed = seed;
    }

    @Override
    public void run(String... args) {
        if (!seed || feries.count() > 0) return;
        int an = LocalDate.now().getYear();
        for (int y = an; y <= an + 1; y++) {
            ferie(y, 1, 1, "Jour de l'an");
            ferie(y, 1, 14, "Fête de la Révolution et de la Jeunesse");
            ferie(y, 3, 20, "Fête de l'Indépendance");
            ferie(y, 4, 9, "Journée des Martyrs");
            ferie(y, 5, 1, "Fête du Travail");
            ferie(y, 7, 25, "Fête de la République");
            ferie(y, 8, 13, "Fête de la Femme");
            ferie(y, 10, 15, "Fête de l'Évacuation");
            ferie(y, 12, 17, "Fête de la Révolution");
        }
    }

    private void ferie(int y, int m, int d, String libelle) {
        feries.save(JourFerie.builder().date(LocalDate.of(y, m, d)).libelle(libelle).build());
    }
}
