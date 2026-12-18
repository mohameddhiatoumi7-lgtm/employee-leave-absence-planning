package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.exception.BusinessException;
import tn.amenbank.rh.exception.NotFoundException;
import tn.amenbank.rh.model.*;
import tn.amenbank.rh.repository.*;
import java.util.List;

@Service
@Transactional
public class AbsenceService {
    private final AbsenceRepository repo;
    private final EmployeRepository employes;
    private final AuthService auth;

    public AbsenceService(AbsenceRepository repo, EmployeRepository employes, AuthService auth) {
        this.repo = repo; this.employes = employes; this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<AbsenceDto> mesAbsences() {
        return repo.findByEmployeIdOrderByDateDesc(auth.current().getId()).stream().map(AbsenceDto::of).toList();
    }

    @Transactional(readOnly = true)
    public List<AbsenceDto> visibles() {
        Employe u = auth.current();
        var l = estRh(u) ? repo.findAllByOrderByDateDesc() : repo.findByEmployeManagerIdOrderByDateDesc(u.getId());
        return l.stream().map(AbsenceDto::of).toList();
    }

    public AbsenceDto enregistrer(AbsenceRequest r) {
        Employe e = cible(r.employeId());
        Absence a = Absence.builder().employe(e).date(r.date()).type(r.type()).justifiee(r.justifiee())
                .motif(r.motif()).dureeHeures(r.dureeHeures() == null ? 8 : r.dureeHeures()).build();
        return AbsenceDto.of(repo.save(a));
    }

    public AbsenceDto justifier(Long id) {
        Absence a = repo.findById(id).orElseThrow(() -> new NotFoundException("Absence introuvable"));
        verifierPerimetre(a.getEmploye());
        a.setJustifiee(true);
        return AbsenceDto.of(a);
    }

    public void supprimer(Long id) {
        Absence a = repo.findById(id).orElseThrow(() -> new NotFoundException("Absence introuvable"));
        verifierPerimetre(a.getEmploye());
        repo.delete(a);
    }

    private Employe cible(Long employeId) {
        Employe e = employes.findById(employeId).orElseThrow(() -> new NotFoundException("Employé introuvable"));
        verifierPerimetre(e);
        return e;
    }

    private void verifierPerimetre(Employe e) {
        Employe u = auth.current();
        if (estRh(u)) return;
        if (e.getManager() == null || !e.getManager().getId().equals(u.getId()))
            throw new BusinessException("Cet employé n'appartient pas à votre équipe");
    }

    private boolean estRh(Employe u) { return u.getRole() == Role.RH || u.getRole() == Role.ADMIN; }
}
