package tn.amenbank.rh.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.model.Employe;
import tn.amenbank.rh.repository.EmployeRepository;
import tn.amenbank.rh.security.JwtService;

@Service
public class AuthService {
    private final EmployeRepository employes;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(EmployeRepository employes, PasswordEncoder encoder, JwtService jwt) {
        this.employes = employes; this.encoder = encoder; this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest req) {
        Employe e = employes.findByEmail(req.email().trim().toLowerCase())
                .filter(Employe::isActif)
                .filter(x -> encoder.matches(req.motDePasse(), x.getMotDePasse()))
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        return new LoginResponse(jwt.generate(e.getEmail(), e.getRole().name()), EmployeDto.of(e));
    }

    /** Employé actuellement authentifié. */
    public Employe current() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return employes.findByEmail(email).orElseThrow(() -> new BadCredentialsException("unknown user"));
    }
}
