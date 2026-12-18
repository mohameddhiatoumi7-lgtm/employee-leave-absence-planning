package tn.amenbank.rh.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.PlanningService;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/planning")
public class PlanningController {
    private final PlanningService service;
    public PlanningController(PlanningService service) { this.service = service; }

    @GetMapping
    public List<PlanningDto> consulter(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.consulter(debut, fin);
    }

    @PostMapping @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public PlanningDto affecter(@Valid @RequestBody PlanningRequest r) { return service.affecter(r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public void supprimer(@PathVariable Long id) { service.supprimer(id); }
}
