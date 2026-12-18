package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.model.*;
import tn.amenbank.rh.repository.*;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final EmployeRepository employes;
    private final DemandeCongeRepository conges;
    private final AbsenceRepository absences;

    public DashboardService(EmployeRepository employes, DemandeCongeRepository conges, AbsenceRepository absences) {
        this.employes = employes; this.conges = conges; this.absences = absences;
    }

    public DashboardDto stats() {
        LocalDate today = LocalDate.now();
        var actifs = employes.findAll().stream().filter(Employe::isActif).toList();
        var enCours = conges.parPeriode(StatutConge.APPROUVEE, today, today);
        long absentsAuj = absences.countByDateBetween(today, today) + enCours.size();
        long absMois = absences.countByDateBetween(today.withDayOfMonth(1), today.withDayOfMonth(today.lengthOfMonth()));
        double solde = actifs.stream().mapToDouble(Employe::getSoldeConges).average().orElse(0);

        Map<TypeConge, Long> parType = new EnumMap<>(TypeConge.class);
        conges.parPeriode(StatutConge.APPROUVEE, today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear()))
                .forEach(d -> parType.merge(d.getType(), 1L, Long::sum));
        Map<String, Long> out = new LinkedHashMap<>();
        parType.forEach((k, v) -> out.put(k.name(), v));

        var prochains = conges.parPeriode(StatutConge.APPROUVEE, today, today.plusDays(30)).stream()
                .sorted(java.util.Comparator.comparing(DemandeConge::getDateDebut)).limit(8).map(CongeDto::of).toList();
        return new DashboardDto(actifs.size(), conges.countByStatut(StatutConge.EN_ATTENTE), absentsAuj, absMois,
                Math.round(solde * 10) / 10.0, out, prochains);
    }
}
