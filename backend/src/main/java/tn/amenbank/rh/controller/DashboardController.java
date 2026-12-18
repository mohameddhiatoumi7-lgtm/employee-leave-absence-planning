package tn.amenbank.rh.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.DashboardService;
import tn.amenbank.rh.service.JourFerieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final DashboardService dashboard;
    private final JourFerieService feries;

    public DashboardController(DashboardService dashboard, JourFerieService feries) { this.dashboard = dashboard; this.feries = feries; }

    @GetMapping("/dashboard") @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public DashboardDto dashboard() { return dashboard.stats(); }

    @GetMapping("/jours-feries")
    public List<JourFerieDto> feries(@RequestParam int annee) { return feries.lister(annee); }

    @PostMapping("/jours-feries") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('RH','ADMIN')")
    public JourFerieDto ajouter(@Valid @RequestBody JourFerieRequest r) { return feries.ajouter(r); }

    @DeleteMapping("/jours-feries/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('RH','ADMIN')")
    public void supprimer(@PathVariable Long id) { feries.supprimer(id); }
}
