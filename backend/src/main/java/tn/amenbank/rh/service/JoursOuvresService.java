package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import tn.amenbank.rh.model.JourFerie;
import tn.amenbank.rh.repository.JourFerieRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

/** Calcul des jours ouvrés (lundi-vendredi, hors jours fériés). */
@Service
public class JoursOuvresService {
    private final JourFerieRepository feries;

    public JoursOuvresService(JourFerieRepository feries) { this.feries = feries; }

    public double compter(LocalDate debut, LocalDate fin) {
        Set<LocalDate> f = feries.findByDateBetweenOrderByDateAsc(debut, fin).stream()
                .map(JourFerie::getDate).collect(Collectors.toSet());
        return debut.datesUntil(fin.plusDays(1))
                .filter(d -> d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY)
                .filter(d -> !f.contains(d)).count();
    }
}
