package tn.amenbank.rh.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.exception.BusinessException;
import tn.amenbank.rh.model.Departement;
import tn.amenbank.rh.model.Employe;
import tn.amenbank.rh.model.Role;
import tn.amenbank.rh.repository.DepartementRepository;
import tn.amenbank.rh.repository.EmployeRepository;
import tn.amenbank.rh.security.JwtService;
import java.util.UUID;

@Service
public class AuthService {
    private final EmployeRepository employes;
    private final DepartementRepository deps;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(EmployeRepository employes, DepartementRepository deps, PasswordEncoder encoder, JwtService jwt) {
        this.employes = employes; this.deps = deps; this.encoder = encoder; this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest req) {
        Employe e = employes.findByEmail(req.email().trim().toLowerCase())
                .filter(Employe::isActif)
                .filter(x -> encoder.matches(req.motDePasse(), x.getMotDePasse()))
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        return new LoginResponse(jwt.generate(e.getEmail(), e.getRole().name()), EmployeDto.of(e));
    }

    /**
     * Inscription publique : le compte est créé en EMPLOYE, sans manager.
     * Sur une installation vierge (aucun administrateur), le premier compte devient ADMIN
     * afin de pouvoir attribuer ensuite les rôles RH et les managers.
     */
    public LoginResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (employes.existsByEmail(email)) throw new BusinessException("Un compte existe déjà avec cet email");
        Role role = employes.existsByRole(Role.ADMIN) ? Role.EMPLOYE : Role.ADMIN;
        Employe e = Employe.builder()
                .matricule("E" + UUID.randomUUID().toString().replace("-", "").substring(0, 7).toUpperCase())
                .nom(r.nom().trim()).prenom(r.prenom().trim()).email(email)
                .motDePasse(encoder.encode(r.motDePasse())).poste(blankToNull(r.poste()))
                .role(role).departement(departement(r.departement()))
                .soldeConges(30).actif(true).build();
        employes.save(e);
        return new LoginResponse(jwt.generate(email, role.name()), EmployeDto.of(e));
    }

    /** Employé actuellement authentifié. */
    public Employe current() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return employes.findByEmail(email).orElseThrow(() -> new BadCredentialsException("unknown user"));
    }

    private Departement departement(String nom) {
        if (nom == null || nom.isBlank()) return null;
        String n = nom.trim();
        return deps.findByNom(n).orElseGet(() -> deps.save(Departement.builder().nom(n).build()));
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
