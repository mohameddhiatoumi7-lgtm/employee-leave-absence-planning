package tn.amenbank.rh.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.EmployeService;
import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {
    private final EmployeService service;
    public EmployeController(EmployeService service) { this.service = service; }

    @GetMapping @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public List<EmployeDto> lister() { return service.lister(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('RH','ADMIN')")
    public EmployeDto creer(@Valid @RequestBody EmployeRequest r) { return service.creer(r); }

    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('RH','ADMIN')")
    public EmployeDto modifier(@PathVariable Long id, @Valid @RequestBody EmployeRequest r) { return service.modifier(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('RH','ADMIN')")
    public void desactiver(@PathVariable Long id) { service.desactiver(id); }
}
