package tn.amenbank.rh.service;

import org.springframework.security.crypto.password.PasswordEncoder;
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
public class EmployeService {
    private final EmployeRepository repo;
    private final DepartementRepository deps;
    private final PasswordEncoder encoder;
    private final AuthService auth;

    public EmployeService(EmployeRepository repo, DepartementRepository deps, PasswordEncoder encoder, AuthService auth) {
        this.repo = repo; this.deps = deps; this.encoder = encoder; this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<EmployeDto> lister() {
        Employe u = auth.current();
        List<Employe> l = (u.getRole() == Role.RH || u.getRole() == Role.ADMIN) ? repo.findAll() : repo.findByManagerId(u.getId());
        return l.stream().map(EmployeDto::of).toList();
    }

    public EmployeDto creer(EmployeRequest r) {
        if (repo.existsByEmail(r.email().toLowerCase())) throw new BusinessException("Email déjà utilisé");
        if (repo.existsByMatricule(r.matricule())) throw new BusinessException("Matricule déjà utilisé");
        if (r.motDePasse() == null || r.motDePasse().length() < 6) throw new BusinessException("Mot de passe requis (6 caractères minimum)");
        verifierDroitsSurRole(r.role(), null);
        Employe e = new Employe();
        appliquer(e, r);
        e.setMotDePasse(encoder.encode(r.motDePasse()));
        return EmployeDto.of(repo.save(e));
    }

    public EmployeDto modifier(Long id, EmployeRequest r) {
        Employe e = repo.findById(id).orElseThrow(() -> new NotFoundException("Employé introuvable"));
        verifierDroitsSurRole(r.role(), e);
        repo.findByEmail(r.email().toLowerCase()).filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new BusinessException("Email déjà utilisé"); });
        appliquer(e, r);
        if (r.motDePasse() != null && !r.motDePasse().isBlank()) e.setMotDePasse(encoder.encode(r.motDePasse()));
        return EmployeDto.of(e);
    }

    /** Désactivation logique (conserve l'historique des congés et absences). */
    public void desactiver(Long id) {
        Employe e = repo.findById(id).orElseThrow(() -> new NotFoundException("Employé introuvable"));
        if (e.getId().equals(auth.current().getId())) throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte");
        e.setActif(false);
    }

    /** La RH gère les comptes métier ; seul l'ADMIN attribue ou modifie le rôle ADMIN. */
    private void verifierDroitsSurRole(Role nouveau, Employe existant) {
        if (auth.current().getRole() == Role.ADMIN) return;
        if (nouveau == Role.ADMIN || (existant != null && existant.getRole() == Role.ADMIN))
            throw new BusinessException("Seul un administrateur peut attribuer ou modifier le rôle ADMIN");
    }

    private void appliquer(Employe e, EmployeRequest r) {
        e.setMatricule(r.matricule()); e.setNom(r.nom()); e.setPrenom(r.prenom());
        e.setEmail(r.email().trim().toLowerCase()); e.setPoste(r.poste()); e.setRole(r.role());
        if (r.soldeConges() != null) e.setSoldeConges(r.soldeConges());
        if (r.actif() != null) e.setActif(r.actif());
        e.setDepartement(r.departement() == null || r.departement().isBlank() ? null
                : deps.findByNom(r.departement()).orElseGet(() -> deps.save(Departement.builder().nom(r.departement()).build())));
        e.setManager(r.managerId() == null ? null
                : repo.findById(r.managerId()).orElseThrow(() -> new NotFoundException("Manager introuvable")));
    }
}
