package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.exception.BusinessException;
import tn.amenbank.rh.exception.NotFoundException;
import tn.amenbank.rh.model.*;
import tn.amenbank.rh.repository.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

@Service
@Transactional
public class PlanningService {
    private final PlanningRepository repo;
    private final EmployeRepository employes;
    private final DemandeCongeRepository conges;
    private final AuthService auth;

    public PlanningService(PlanningRepository repo, EmployeRepository employes, DemandeCongeRepository conges, AuthService auth) {
        this.repo = repo; this.employes = employes; this.conges = conges; this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<PlanningDto> consulter(LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) throw new BusinessException("Période invalide");
        if (debut.plusDays(93).isBefore(fin)) throw new BusinessException("La période ne peut pas dépasser 3 mois");
        Employe u = auth.current();
        List<PlanningEntry> l;
        if (u.getRole() == Role.RH || u.getRole() == Role.ADMIN) l = repo.findByDateBetweenOrderByDateAsc(debut, fin);
        else if (u.getRole() == Role.MANAGER) {
            l = new java.util.ArrayList<>(repo.findByEmployeManagerIdAndDateBetweenOrderByDateAsc(u.getId(), debut, fin));
            l.addAll(repo.findByEmployeIdAndDateBetweenOrderByDateAsc(u.getId(), debut, fin));
        } else l = repo.findByEmployeIdAndDateBetweenOrderByDateAsc(u.getId(), debut, fin);
        return l.stream().map(PlanningDto::of).toList();
    }

    /** Crée ou remplace l'affectation d'un employé pour un jour donné. */
    public PlanningDto affecter(PlanningRequest r) {
        Employe e = employes.findById(r.employeId()).orElseThrow(() -> new NotFoundException("Employé introuvable"));
        Employe u = auth.current();
        boolean rh = u.getRole() == Role.RH || u.getRole() == Role.ADMIN;
        boolean equipe = e.getManager() != null && e.getManager().getId().equals(u.getId());
        if (!rh && !equipe && !e.getId().equals(u.getId())) throw new BusinessException("Cet employé n'appartient pas à votre équipe");
        if (r.date().getDayOfWeek() == DayOfWeek.SUNDAY && r.shift() != Shift.REPOS)
            throw new BusinessException("Le dimanche est un jour de repos");
        if (r.shift() != Shift.REPOS && !conges.chevauchements(e.getId(), r.date(), r.date(), EnumSet.of(StatutConge.APPROUVEE)).isEmpty())
            throw new BusinessException("L'employé est en congé ce jour-là");
        PlanningEntry p = repo.findByEmployeIdAndDate(e.getId(), r.date())
                .orElseGet(() -> PlanningEntry.builder().employe(e).date(r.date()).build());
        p.setShift(r.shift());
        p.setNote(r.note());
        return PlanningDto.of(repo.save(p));
    }

    public void supprimer(Long id) {
        PlanningEntry p = repo.findById(id).orElseThrow(() -> new NotFoundException("Affectation introuvable"));
        Employe u = auth.current();
        boolean rh = u.getRole() == Role.RH || u.getRole() == Role.ADMIN;
        Employe m = p.getEmploye().getManager();
        if (!rh && (m == null || !m.getId().equals(u.getId()))) throw new BusinessException("Cet employé n'appartient pas à votre équipe");
        repo.delete(p);
    }
}
