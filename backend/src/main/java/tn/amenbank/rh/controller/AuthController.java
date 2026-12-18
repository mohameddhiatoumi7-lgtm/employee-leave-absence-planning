package tn.amenbank.rh.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.AuthService;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) { return auth.login(r); }

    @GetMapping("/me")
    public EmployeDto me() { return EmployeDto.of(auth.current()); }
}
