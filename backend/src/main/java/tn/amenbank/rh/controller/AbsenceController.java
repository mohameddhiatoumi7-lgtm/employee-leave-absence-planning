package tn.amenbank.rh.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.AbsenceService;
import java.util.List;

@RestController
@RequestMapping("/api/absences")
public class AbsenceController {
    private final AbsenceService service;
    public AbsenceController(AbsenceService service) { this.service = service; }

    @GetMapping("/mes-absences")
    public List<AbsenceDto> mesAbsences() { return service.mesAbsences(); }

    @GetMapping @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public List<AbsenceDto> visibles() { return service.visibles(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public AbsenceDto enregistrer(@Valid @RequestBody AbsenceRequest r) { return service.enregistrer(r); }

    @PutMapping("/{id}/justifier") @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public AbsenceDto justifier(@PathVariable Long id) { return service.justifier(id); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public void supprimer(@PathVariable Long id) { service.supprimer(id); }
}
